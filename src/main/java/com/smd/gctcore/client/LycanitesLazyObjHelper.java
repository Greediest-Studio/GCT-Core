package com.smd.gctcore.client;

import com.smd.gctcore.gctcore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * Supports deferred (lazy) parsing of Lycanites Mobs Wavefront OBJ models so creature renderers
 * do not synchronously parse 100+ OBJ meshes on the main thread during startup.
 */
public final class LycanitesLazyObjHelper {

    private static final ThreadLocal<Integer> INIT_MODEL_DEPTH = new ThreadLocal<>();

    public static final IResource EMPTY_RESOURCE = new IResource() {
        @Override
        public ResourceLocation getResourceLocation() {
            return new ResourceLocation("lycanitesmobs", "empty");
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(new byte[0]);
        }

        @Override
        public boolean hasMetadata() {
            return false;
        }

        @Nullable
        @Override
        public <T extends IMetadataSection> T getMetadata(String sectionName) {
            return null;
        }

        @Override
        public String getResourcePackName() {
            return "gctcore-lazy";
        }

        @Override
        public void close() {
        }
    };

    private static volatile boolean reflectionResolved;
    private static volatile Constructor<?> objLoaderCtor;
    private static volatile Method objLoaderLoadModel;
    private static volatile Constructor<?> meshCtor;
    private static volatile Field objObjectMeshField;
    private static volatile Method indexedModelToMesh;

    private LycanitesLazyObjHelper() {
    }

    public static void enterInitModel() {
        Integer depth = INIT_MODEL_DEPTH.get();
        INIT_MODEL_DEPTH.set(depth == null ? 1 : depth + 1);
    }

    public static void exitInitModel() {
        Integer depth = INIT_MODEL_DEPTH.get();
        if (depth == null || depth <= 1) {
            INIT_MODEL_DEPTH.remove();
        } else {
            INIT_MODEL_DEPTH.set(depth - 1);
        }
    }

    public static boolean isSuppressingEmptyCheck() {
        Integer depth = INIT_MODEL_DEPTH.get();
        return depth != null && depth > 0;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List createLazyObjList(final ClassLoader cl, final ResourceLocation location) {
        final LazyObjList list = new LazyObjList();
        list.setLoader(new Runnable() {
            @Override
            public void run() {
                loadObjObjects(cl, location, list);
            }
        });
        return list;
    }

    private static void ensureReflection(ClassLoader cl) throws Exception {
        if (reflectionResolved) {
            return;
        }
        synchronized (LycanitesLazyObjHelper.class) {
            if (reflectionResolved) {
                return;
            }
            Class<?> objLoaderClass = Class.forName("com.lycanitesmobs.client.obj.OBJLoader", false, cl);
            Class<?> meshClass = Class.forName("com.lycanitesmobs.client.obj.Mesh", false, cl);
            Class<?> objObjectClass = Class.forName("com.lycanitesmobs.client.obj.ObjObject", false, cl);
            Class<?> indexedModelClass = Class.forName("com.lycanitesmobs.client.obj.IndexedModel", false, cl);

            objLoaderCtor = objLoaderClass.getDeclaredConstructor();
            objLoaderCtor.setAccessible(true);
            objLoaderLoadModel = objLoaderClass.getMethod("loadModel", String.class, String.class);

            meshCtor = meshClass.getDeclaredConstructor();
            meshCtor.setAccessible(true);

            objObjectMeshField = objObjectClass.getField("mesh");
            indexedModelToMesh = indexedModelClass.getMethod("toMesh", meshClass);

            reflectionResolved = true;
        }
    }

    @SuppressWarnings("rawtypes")
    private static void loadObjObjects(ClassLoader cl, ResourceLocation location, LazyObjList target) {
        if (location == null) {
            return;
        }
        try {
            ensureReflection(cl);
            String locStr = location.toString();
            String content;
            IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(location);
            try (InputStream is = resource.getInputStream()) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream(16384);
                byte[] buf = new byte[8192];
                int read;
                while ((read = is.read(buf)) != -1) {
                    baos.write(buf, 0, read);
                }
                content = new String(baos.toByteArray(), StandardCharsets.UTF_8);
            }
            int slash = locStr.lastIndexOf('/');
            String basePath = slash >= 0 ? locStr.substring(0, slash + 1) : "";

            Object loader = objLoaderCtor.newInstance();
            HashMap map = (HashMap) objLoaderLoadModel.invoke(loader, basePath, content);
            if (map == null || map.isEmpty()) {
                return;
            }
            List<Object> loaded = new ArrayList<>(map.size());
            for (Object rawEntry : map.entrySet()) {
                Map.Entry entry = (Map.Entry) rawEntry;
                Object objObject = entry.getKey();
                Object indexedModel = entry.getValue();
                Object mesh = meshCtor.newInstance();
                objObjectMeshField.set(objObject, mesh);
                indexedModelToMesh.invoke(indexedModel, mesh);
                loaded.add(objObject);
            }
            target.populateRaw(loaded);
        } catch (Throwable t) {
            gctcore.LOGGER.error("[GCTCore-Lycanites] Failed to lazily load OBJ model {}", location, t);
        }
    }

    public static final class LazyObjList extends AbstractList<Object> {
        private final ArrayList<Object> delegate = new ArrayList<>();
        private Runnable loader;
        private volatile boolean loaded;

        void setLoader(Runnable loader) {
            this.loader = loader;
        }

        void populateRaw(List<Object> items) {
            delegate.clear();
            delegate.addAll(items);
        }

        private void ensureLoaded() {
            if (loaded) {
                return;
            }
            synchronized (this) {
                if (loaded) {
                    return;
                }
                Runnable r = this.loader;
                this.loader = null;
                try {
                    if (r != null) {
                        r.run();
                    }
                } finally {
                    loaded = true;
                }
            }
        }

        @Override
        public boolean isEmpty() {
            if (!loaded && isSuppressingEmptyCheck()) {
                return false;
            }
            ensureLoaded();
            return delegate.isEmpty();
        }

        @Override
        public int size() {
            ensureLoaded();
            return delegate.size();
        }

        @Override
        public Object get(int index) {
            ensureLoaded();
            return delegate.get(index);
        }

        @Override
        public Object set(int index, Object element) {
            ensureLoaded();
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, Object element) {
            ensureLoaded();
            delegate.add(index, element);
        }

        @Override
        public Object remove(int index) {
            ensureLoaded();
            return delegate.remove(index);
        }

        @Override
        public Iterator<Object> iterator() {
            ensureLoaded();
            return delegate.iterator();
        }

        @Override
        public ListIterator<Object> listIterator(int index) {
            ensureLoaded();
            return delegate.listIterator(index);
        }
    }
}

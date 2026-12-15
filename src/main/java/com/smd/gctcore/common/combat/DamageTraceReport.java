package com.smd.gctcore.common.combat;

import com.smd.gctcore.gctcore;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

final class DamageTraceReport {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("uuuu-MM-dd_HH-mm-ss-SSS", Locale.ROOT);

    static final class Entry {
        private final List<Entry> children = new ArrayList<>();
        private ITextComponent label;
        private ITextComponent result;

        Entry(ITextComponent label) {
            this.label = label;
        }

        Entry add(ITextComponent label) {
            Entry child = new Entry(label);
            children.add(child);
            return child;
        }

        void moveChildrenTo(Entry destination) {
            destination.children.addAll(children);
            children.clear();
        }

        void complete(ITextComponent summary, ITextComponent details) {
            label = summary;
            result = details;
        }

        private void appendHtml(StringBuilder html) {
            if (children.isEmpty() && result == null) {
                html.append("<p class=\"step\">").append(escape(text(label))).append("</p>");
                return;
            }
            html.append("<details open><summary>").append(escape(text(label))).append("</summary><div class=\"children\">");
            for (Entry child : children) child.appendHtml(html);
            if (result != null) {
                html.append("<p class=\"outcome\">").append(escape(text(result))).append("</p>");
            }
            html.append("</div></details>");
        }
    }

    private DamageTraceReport() {}

    static void save(EntityPlayerMP player, Entry root, List<ITextComponent> transcript) {
        try {
            Path folder = player.getServer().getFile("damage_check").toPath();
            String timestamp = TIMESTAMP.format(LocalDateTime.now());
            String filename = "damage-" + timestamp + "-" + UUID.randomUUID() + ".html";
            String title = I18n.translateToLocal("item.gctcore.damage_trace.name");
            String original = I18n.translateToLocal("damage_trace.gctcore.report_chat");
            StringBuilder tree = new StringBuilder();
            for (Entry child : root.children) child.appendHtml(tree);
            StringBuilder chat = new StringBuilder();
            for (ITextComponent line : transcript) chat.append(escape(text(line))).append('\n');
            String heading = escape(title);
            String metadata = escape(player.getName()) + " &middot; " + timestamp;
            String steps = tree.toString();
            String transcriptHtml = chat.toString();
            CompletableFuture.runAsync(() -> write(folder, filename, heading, metadata,
                    escape(original), steps, transcriptHtml));
        } catch (RuntimeException exception) {
            gctcore.LOGGER.warn("Could not prepare damage report", exception);
        }
    }

    private static void write(Path folder, String filename, String title, String metadata,
                              String chatTitle, String tree, String chat) {
        try (InputStream template = DamageTraceReport.class.getResourceAsStream("/assets/gctcore/damage_report.html")) {
            if (template == null) throw new IOException("Missing damage report template");
            String html = String.format(Locale.ROOT, IOUtils.toString(template, StandardCharsets.UTF_8),
                    title, title, metadata, title, tree, chatTitle, chat);
            Files.createDirectories(folder);
            Path temporary = Files.createTempFile(folder, "damage-", ".tmp");
            try {
                Files.write(temporary, html.getBytes(StandardCharsets.UTF_8));
                Path report = folder.resolve(filename);
                try {
                    Files.move(temporary, report, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ignored) {
                    Files.move(temporary, report);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException | RuntimeException exception) {
            gctcore.LOGGER.warn("Could not write damage report {}", folder.resolve(filename), exception);
        }
    }

    private static String text(ITextComponent component) {
        return TextFormatting.getTextWithoutFormattingCodes(component.getUnformattedText());
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}

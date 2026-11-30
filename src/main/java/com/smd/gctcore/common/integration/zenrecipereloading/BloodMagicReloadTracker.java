package com.smd.gctcore.common.integration.zenrecipereloading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Tracks Blood Magic recipe instances added by a single CraftTweaker action so
 * ZenRecipeReloading can remove them directly by instance on undo, avoiding
 * OreDictionary lookups after CrT ore entries have already been rolled back.
 */
public final class BloodMagicReloadTracker<T> {

    private Set<T> beforeSnapshot;
    private List<T> addedRecipes;
    private boolean tracked;

    public void beforeApply(Set<T> recipes) {
        if (recipes == null) {
            return;
        }
        Set<T> snapshot = Collections.newSetFromMap(new IdentityHashMap<T, Boolean>(recipes.size() * 2 + 1));
        snapshot.addAll(recipes);
        this.beforeSnapshot = snapshot;
        this.addedRecipes = null;
        this.tracked = true;
    }

    public void afterApply(Set<T> recipes) {
        if (!this.tracked || this.beforeSnapshot == null || recipes == null) {
            return;
        }
        List<T> added = new ArrayList<T>(1);
        for (T recipe : recipes) {
            if (!this.beforeSnapshot.contains(recipe)) {
                added.add(recipe);
            }
        }
        this.addedRecipes = added;
        this.beforeSnapshot = null;
    }

    public boolean undo(Set<T> recipes) {
        if (!this.tracked) {
            return false;
        }
        if (this.addedRecipes != null && recipes != null) {
            for (T recipe : this.addedRecipes) {
                recipes.remove(recipe);
            }
        }
        this.beforeSnapshot = null;
        this.addedRecipes = null;
        this.tracked = false;
        return true;
    }
}

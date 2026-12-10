package thebetweenlands.common.config;

public final class BetweenlandsConfig {

    public static final General GENERAL = new General();
    public static final Debug DEBUG = new Debug();

    public static final class General {
        public boolean overrideConflictingVanillaRecipes;
        public boolean overrideAnyConflictingRecipes;
    }

    public static final class Debug {
        public boolean debugRecipeOverrides;
    }
}

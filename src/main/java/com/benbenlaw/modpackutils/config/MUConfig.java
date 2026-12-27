package com.benbenlaw.modpackutils.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class MUConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<String> serverName;
    public static final ModConfigSpec.ConfigValue<String> serverIP;
    public static final ModConfigSpec.ConfigValue<String> discordURL;
    public static final ModConfigSpec.ConfigValue<String> modpackName;
    public static final ModConfigSpec.ConfigValue<String> modpackVersion;
    public static final ModConfigSpec.ConfigValue<Boolean> updateChecker;
    public static final ModConfigSpec.ConfigValue<Integer> projectID;
    public static final ModConfigSpec.ConfigValue<Double> horizonHeight;
    public static final ModConfigSpec.ConfigValue<Boolean> enabledVoidProtection;
    public static final ModConfigSpec.ConfigValue<Double> climbableBlockSpeed;
    public static final ModConfigSpec.ConfigValue<String> piglinBarteringItem;
    public static final ModConfigSpec.ConfigValue<String> snifferCooldown;
    public static final ModConfigSpec.ConfigValue<String> startingDimension;
    public static final ModConfigSpec.ConfigValue<Boolean> flatDimensions;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> flatDimensionBiomes;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> flatDimensionLayers;
    public static final ModConfigSpec.ConfigValue<Boolean> flatDimensionFeatures;
    public static final ModConfigSpec.ConfigValue<Boolean> disableSkeletonHorseTrap;



    static {

        //Modpack Config
        BUILDER.comment("Modpack Configuration Settings");

        //Server
        BUILDER.push("Custom server in multiplayer Screen");

        serverName = BUILDER.comment("Name of the server").define("Server Name", "");
        serverIP = BUILDER.comment("IP of the server").define("Server IP", "");

        BUILDER.pop();

        //Update Checker
        BUILDER.push("Check if the modpack has any updates available");

        updateChecker = BUILDER.comment("Check if the modpack has any updates available, default = false")
                .define("Update Checker", false);

        projectID = BUILDER.comment("Project ID for the modpack, found on curse forge")
                .define("Project ID", 0);

        BUILDER.pop();

        //Misc
        BUILDER.push("Misc Modpack Settings");

        modpackName = BUILDER.comment("Modpack name shown in /modpack").define("Modpack name", "");
        modpackVersion = BUILDER.comment("Version of the modpack shown in /modpack").define("Modpack Version", "");

        discordURL = BUILDER.comment("Add a URL to link your discord, BBL Discord = https://discord.gg/benbenlaw")
                .define("Discord URL", "");

        horizonHeight = BUILDER.comment("Set the horizon height, default = 0.0, if in skyblock modpacks set to -64.0")
                .define("Horizon Height", 0.0);

        enabledVoidProtection = BUILDER.comment("If enabled, players will be teleported to their spawn point if they fall into the void, default = false")
                .define("Enable Void Protection", false);

        climbableBlockSpeed = BUILDER.comment("Speed that blocks in the modpackutils:climbable_blocks tag can be climbed, default = 0.15")
                .define("Climbable Block Speed", 0.15);

        piglinBarteringItem = BUILDER.comment("Item that piglins will barter for, default = minecraft:gold_ingot")
                .define("Piglin Bartering Item", "minecraft:gold_ingot");

        snifferCooldown = BUILDER.comment("The cooldown applied after a Sniffy works in ticks, default = 9600")
                .define("Sniffer Cooldown", "9600");

        startingDimension = BUILDER.comment("Dimension players spawn in on first join and when they have no valid bed or respawn anchor, e.g. minecraft:the_nether. Leave empty to disable, default = empty")
                .define("Starting Dimension", "");

        flatDimensions = BUILDER.comment("If the overworld is a superflat world, make every other dimension superflat too (uses the same layers), default = false")
                .define("Flat Dimensions", false);

        flatDimensionBiomes = BUILDER.comment("Biome used for a flat dimension, as dimension=biome in quotes, e.g. \"modpack:preset=minecraft:plains\". The biome must be one the dimension already uses. Dimensions not listed keep their only biome, or use the overworld flat biome")
                .defineList("Flat Dimension Biomes", java.util.Collections.emptyList(), () -> "", element -> element instanceof String);

        flatDimensionLayers = BUILDER.comment("Layers for a flat dimension, bottom to top, as dimension=block*height,block*height in quotes, e.g. \"modpack:preset=minecraft:bedrock*1,minecraft:stone*60,minecraft:grass_block*1\". Dimensions not listed use the overworld flat layers")
                .defineList("Flat Dimension Layers", java.util.Collections.emptyList(), () -> "", element -> element instanceof String);

        flatDimensionFeatures = BUILDER.comment("Generate biome features (trees, ores, flowers etc.) in flat dimensions even if the overworld superflat preset has features turned off, default = false")
                .define("Flat Dimension Features", false);

        disableSkeletonHorseTrap = BUILDER.comment("If enabled, skeleton horses will not be able to spawn as traps, default = false")
                .define("Disable Skeleton Horse Trap", false);

        BUILDER.pop();

        //LAST
        SPEC = BUILDER.build();

    }
}

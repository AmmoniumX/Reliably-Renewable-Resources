# Reliably Renewable Resources

This mod adds "resource nodes", naturally spawning "ores" that can be activated to become an "infinite"/renewable source of minerals.

## Unique features

There are many mods that try to add this mechanic of "renewable ores", so this is not a new idea. However, this mod makes some important design decisions that make it unique and more balanced/easy to integrate with other mods. Specifically:

- **Resource nodes are breakable by default** - This won't break your modded quarry or create mining train, blocks _will_ be broken and your mining machines will continue doing their job
- **Built-in scanner tool, using vanilla locator bar** - Using the vanilla locator bar added on 1.21 that shows icons for the directions other players are, this mod adds its own scanning tool which will show you ore icons on the bar when used.
- **Built-in KubeJS compatibility** - For Modpack Developers, adding new types of resource nodes as well as worldgen for deposits is as easy as a simple function calls inside KubeJS. For more information, see [docs/kubejs.md](https://github.com/AmmoniumX/Reliably-Renewable-Resources/blob/main/docs/kubejs.md)
- **Highly Configurable** - You can configure the range for the scanner tool as well as the ore drop multiplier in your server configs, allowing server owners to balance them as necessary.
- **Built-in Patchouli docs** - In-game Patchouli guidebook that explains how to use the mod
- **Unique world generation** - underground resource deposits are the most frequent and richest, but there are also surface boulder deposits for some minerals if you want to mine them from the surface.

## Planned Features

- **Built-in mod compatibility** - Automatically adds the respective resource nodes and deposits for modded materials when mods such as Mekanism, Thermal, or Create are added.

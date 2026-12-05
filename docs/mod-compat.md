# Nodes for other mods' ores

When one of these mods is loaded, Resource Nodes adds nodes for its ores, with deposits, without
any configuration. Each node belongs to one mod and uses that mod's own ore textures:

| Node type | Mod | Drops (full node) | Tool | Pockets (rarity, Y, nodes) | Boulders |
|---|---|---|---|---|---|
| `mekanism_osmium` | Mekanism | 1 `#c:raw_materials/osmium` | stone | 32, -24 to 72, 3–6 | 96, 4–7 |
| `mekanism_tin` | Mekanism | 1 `#c:raw_materials/tin` | stone | 32, -16 to 96, 4–7 | 96, 4–7 |
| `thermal_tin` | Thermal Foundation | 1 `#c:raw_materials/tin` | stone | 32, -16 to 96, 4–7 | 96, 4–7 |
| `mekanism_lead` | Mekanism | 1 `#c:raw_materials/lead` | stone | 32, -40 to 40, 3–6 |  |
| `thermal_lead` | Thermal Foundation | 1 `#c:raw_materials/lead` | iron | 32, -40 to 40, 3–6 |  |
| `immersiveengineering_lead` | Immersive Engineering | 1 `#c:raw_materials/lead` | iron | 32, -40 to 40, 3–6 |  |
| `mekanism_uranium` | Mekanism | 1 `#c:raw_materials/uranium` | iron | 40, -58 to 16, 2–4 |  |
| `immersiveengineering_uranium` | Immersive Engineering | 1 `#c:raw_materials/uranium` | iron | 40, -58 to 16, 2–4 |  |
| `mekanism_fluorite` | Mekanism | 2–4 `#c:gems/fluorite` | stone | 32, -58 to 24, 3–5 |  |
| `thermal_silver` | Thermal Foundation | 1 `#c:raw_materials/silver` | iron | 36, -58 to 32, 3–5 |  |
| `immersiveengineering_silver` | Immersive Engineering | 1 `#c:raw_materials/silver` | iron | 36, -58 to 32, 3–5 |  |
| `thermal_nickel` | Thermal Foundation | 1 `#c:raw_materials/nickel` | iron | 36, -40 to 40, 3–5 |  |
| `immersiveengineering_nickel` | Immersive Engineering | 1 `#c:raw_materials/nickel` | iron | 36, -40 to 40, 3–5 |  |
| `immersiveengineering_aluminum` | Immersive Engineering | 1 `#c:raw_materials/aluminum` | stone | 32, 40 to 96, 4–7 | 96, 4–7 |
| `create_zinc` | Create | 1 `#c:raw_materials/zinc` | stone | 32, -24 to 72, 4–7 | 96, 4–7 |

A node type `<type>` has the blocks `resourcenodes:<type>_node` and `resourcenodes:deepslate_<type>_node`,
with the mod's stone and deepslate ore textures.

**One node per ore**: when several loaded mods have the same ore, only the first of their types in
the table is added: Mekanism first, then Thermal Foundation, then Immersive Engineering. With
Mekanism and Thermal Foundation both loaded, there is `mekanism_tin` and no `thermal_tin`. Changing which mods are installed in an existing world can change which type is
used, and the blocks of a type that is no longer added disappear from the world.

As with the built-in nodes, world generated (inactive) nodes drop 2x the minimum to 4x the maximum,
and Fortune applies like on ores.

- **Drops** use the common item tags, so the node works with any mod's raw ore. If several mods
  put an item in the tag, each drop is one of them at random; unify them with a tag edit if needed.
- **Data** for a node that isn't added (its mods aren't loaded) is skipped with the condition
  `resourcenodes:node_type`, so it causes no errors.

## Turning them off

The nodes are added when the game starts, so clients and servers must agree on them. To leave some
out, list their types in `config/resourcenodes-startup.toml` and restart. Disabling the
preferred type of an ore lets the next loaded mod's type be added instead: below, with Thermal
Foundation loaded, `thermal_tin`.

```toml
disabledModNodes = ["mekanism_uranium", "mekanism_tin"]
```

To keep a node but change or remove its deposits, use the KubeJS `ResourceNodesEvents.deposits`
event (see [KubeJS integration](kubejs.md)), for example `event.remove('mekanism_uranium')` or
`event.pocket('mekanism_tin', pocket => pocket.rarity(48))`. A node type of the same name made with the KubeJS
`ResourceNodesEvents.registerNodes` event takes the place of the mod default's blocks, drops
and textures; the default deposits stay until the `deposits` event changes them.

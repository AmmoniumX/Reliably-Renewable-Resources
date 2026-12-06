# KubeJS integration

With [KubeJS](https://kubejs.com) installed, modpacks can add node types for other minerals and
change where nodes generate. There are two events, used in two different script folders:

| Event | Folder | Does | Applies |
|---|---|---|---|
| `ReliablyRenewableEvents.registerNodes` | `kubejs/startup_scripts` | Adds node types: blocks, items, drops, textures | After a full game restart |
| `ReliablyRenewableEvents.deposits` | `kubejs/server_scripts` | Adds, replaces and removes deposits (world generation) of any node type | When a world loads, in chunks generated from then on |

The two are separate because node blocks can only be registered while the game starts, while
deposits are world generation data that can differ between worlds. A node type does not need any
deposits: one without them can still be obtained in other ways, such as crafting.

Clients joining a server need the same startup scripts as the server, as with any KubeJS-added block.

## Adding node types

```js
// kubejs/startup_scripts/resource_nodes.js
ReliablyRenewableEvents.registerNodes(event => {
  event.create('osmium')
    .displayName('Osmium')
    .color(0x9FB7C9)
    .drop('mekanism:raw_osmium', 1, 1)
    .toolTier('iron')

  event.create('tin')
    .color(0xD9DCE0)
    .drop('mekanism:raw_tin')
    .texture('kubejs:block/tin_node')
    .deepslateTexture('kubejs:block/deepslate_tin_node')
})
```

`event.create(name)` adds two blocks with items, `reliablyrenewable:<name>_node` and
`reliablyrenewable:deepslate_<name>_node`. The name may only use `a-z`, `0-9` and `_`, and can't be one
of the built-in types (`coal`, `iron`, `copper`, `gold`, `redstone`, `emerald`, `lapis`, `diamond`).

| Method | Required | Default | Meaning |
|---|---|---|---|
| `.color(0xRRGGBB)` | yes | | Color of the ore. Tints the default texture and colors the mining dust and scanner markers. |
| `.drop(item)` / `.drop(item, min, max)` | yes | 1 to 1 | Item a node drops, before Fortune. Inactive (world generated) and full nodes drop the same. |
| `.displayName(name)` | | name in title case | English name without "Deepslate" or "Node": `'Osmium'` gives "Osmium Node" and "Deepslate Osmium Node". |
| `.fortune('ore' \| 'uniform')` | | `'ore'` | How Fortune adds drops: like iron or diamond ore, or like redstone. |
| `.toolTier('none' \| 'stone' \| 'iron' \| 'diamond')` | | `'stone'` | Lowest pickaxe that can mine the node. |
| `.hardness(value)` | | 50 (obsidian) | How hard the node is to mine, like a block's hardness (stone is 1.5). The same for both variants and for inactive and full nodes. |
| `.texture(id)` | | tinted stone node | Texture of the stone node, such as `'kubejs:block/tin_node'` for `kubejs/assets/kubejs/textures/block/tin_node.png`. |
| `.deepslateTexture(id)` | | tinted deepslate node | Texture of the deepslate node. |

Without a texture, a node uses the mod's stone or deepslate node texture with the ore spots tinted
in `color`. Emptied nodes always use the mod's shared empty node textures.

A node with a mistake (no color, no drop, an unknown option) is not added and is reported as a
startup script error in `logs/kubejs/startup.log`. Like any KubeJS startup error, this stops the
game from loading until the script is fixed. A drop item that doesn't exist is reported in
`logs/kubejs/server.log`, and the node then drops nothing.

The generated loot tables (`reliablyrenewable:blocks/<block id>`) can be replaced like any other, for
example with a data pack or KubeJS loot events.

## Deposits

```js
// kubejs/server_scripts/resource_nodes.js
ReliablyRenewableEvents.deposits(event => {
  // Underground pockets and surface boulders for a script-defined type
  event.pocket('osmium', pocket => pocket.rarity(32).height(-24, 56).nodes(4, 7))
  event.boulder('osmium', boulder => boulder.rarity(96).biomes('#minecraft:is_forest'))

  // Change a built-in deposit
  event.pocket('diamond', pocket => pocket.rarity(64).height(-58, 0).nodes(2, 3))

  // Remove built-in deposits
  event.removeBoulder('iron')
  event.remove('coal')
})
```

Each node type has at most one pocket deposit and one boulder deposit. Setting one replaces the
type's existing one (built-in or earlier in the script), and the last call for a type wins.

| Method | Meaning |
|---|---|
| `event.pocket(type)` / `event.pocket(type, settings)` | Sets the type's underground pockets: clusters of nodes in the rock, stone or deepslate to match the rock around them. |
| `event.boulder(type)` / `event.boulder(type, settings)` | Sets the type's surface boulders: stone boulders with stone nodes in their tops. |
| `event.remove(type)` | Removes both of the type's deposits. |
| `event.removePocket(type)` | Removes the type's pockets. |
| `event.removeBoulder(type)` | Removes the type's boulders. |

Settings, all optional:

| Setting | Pocket default | Boulder default | Meaning |
|---|---|---|---|
| `.rarity(chunks)` | 32 | 96 | A deposit generates on average once every this many chunks. Higher is rarer. |
| `.nodes(min, max)` | 3 to 6 | 4 to 7 | Nodes per deposit, from 1 to 64. |
| `.biomes(biomes)` | `'#minecraft:is_overworld'` | `'#minecraft:is_overworld'` | A biome tag (`'#minecraft:is_mountain'`) or one biome (`'minecraft:plains'`). |
| `.height(minY, maxY)` | -32 to 64 | (pockets only) | Lowest and highest Y of a pocket's center. |

For reference, the built-in pockets use a rarity of 24 to 40 and 2 to 7 nodes, and the built-in
boulders a rarity of 64 to 160.

World generation settings are read when a world loads, so after editing deposits, rejoin the
world (`/reload` is not enough). Existing chunks keep the nodes they already have.

## How it works

- `registerNodes` runs when the node blocks are registered, after KubeJS has loaded the startup
  scripts. The new types are added after the built-in ones.
- The blocks' models, block states, item models, scanner icons and English names are generated
  into KubeJS's client resources. Their loot tables and tool tags go into KubeJS's server data: the
  tags `reliablyrenewable:added_nodes/mineable/pickaxe` and `reliablyrenewable:added_nodes/needs_<tier>_tool`,
  which the vanilla tool tags include.
- `deposits` runs each time the server loads its data. Each deposit becomes the same configured
  feature, placed feature and NeoForge biome modifier as a built-in deposit
  (`reliablyrenewable:<type>_node_pocket` or `reliablyrenewable:<type>_node_boulder`). KubeJS's data loads
  after mod data, so these replace built-in entries of the same name. Removing a deposit replaces its
  biome modifier with one that adds no features to no biomes.

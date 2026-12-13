# Tinkers' Modifier Modifier

Allows modpack creators to modify properties of Tinkers' Construct tool modifiers.

## Configuring Mutations

In your `.minecraft/config` folder, create a JSON document called `tconmodmod.json`. The document root should be a `ModifierEntry[]`, the specification for which is as follows:

```ts
// Represents a single modifier to be mutated
interface ModifierEntry {
    modifier?: string          // Identifier of the modifier to mutate
    modifiers?: string[]       // Alternatively, a list of identifiers to mutate
    mutations: MutationEntry[] // Set of mutations to apply to the modifier
}
```

The `MutationEntry` objects are specified as follows:

```ts
// Represents a single mutation to be applied to a modifier
interface MutationEntry {
    type: string // An identifier for the mutation type
}

// Mutates the in-game colour for the modifier
interface ColourMutationEntry extends MutationEntry {
    type: "colour"
    value: string // A 6-digit hex string for the modifier's colour
}

// Mutates the amount of material necessary for one level of the modifier
interface QuantityMutationEntry extends MutationEntry {
    type: "per_level"
    value: integer // The amount of material needed for one level of the modifier
}

// Mutates the ingredients used to apply the modifier
interface MaterialMutationEntry extends MutationEntry {
    type: "material"
    value: Ingredient[] // The set of possible ingredients that can apply the modifier
}

// Mutates the maximum number of levels the modifier stacks to
interface MaxLevelMutationEntry extends MutationEntry {
    type: "max_level"
    value: integer // The new maximum level the modifier stacks to
}

// Mutates an embossment such that it ignores the embossment limit
interface UnlimitedEmbossMutationEntry extends MutationEntry {
    type: "unlimited_emboss"
}

// Mutates the way a modifier consumes modifier slots
interface ModSlotsMutationEntry extends MutationEntry {
    type: "mod_slots"
    value: "none" | "first" | "all" // the way the modifier consumes slots
    // "none" -> the modifier consumes no slots
    // "first" -> the modifier consumes only one slot when first applied
    // "all" -> every individual level of the modifier consumes one slot
}
```

Some mutations (e.g. `material`) require item stack matchers for matching ingredients. Those are specified as follows:

```ts
// Represents an item stack matcher used for matching recipe ingredients
interface Ingredient {
    type: string    // An identifier for the ingredient type
    value?: integer // (Default = 1) The number of "units" of material applied per match
}

// Matches items using the ore dictionary
interface OreDictIngredient extends Ingredient {
    type: "ore"
    ore: string      // The ore dictionary name to match against
    amount?: integer // (Default = 1) The amount of the item needed
    value?: integer  // (Default = 1) The number of "units" of material applied per amount
}

// Matches items by registry name
interface ItemIngredient extends Ingredient {
    type: "item"
    item: string     // The matched item's registry name
    amount?: integer // (Default = 1) The amount of the item needed
    meta?: integer   // (Default = 0) The metadata value to match against
    value?: integer  // (Default = 1) The number of "units" of material applied per amount
}

// Matches a combination of several items (like the beheading modifier)
interface ItemCombinationIngredient extends Ingredient {
    type: "item_combination"
    items: {           // the required item combination
        item: string   // The matched item's registry name
        meta?: integer // (Default = 0) The metadata value to match against
    }[],
    value?: integer    // (Default = 1) The number of "units" of material applied per match
}
```

In addition to the mutation configuration as specified above, the main `tconmodmod.cfg` configuration file contains some useful options:

* Print all modifier IDs on game startup -- useful for discovering modifiers with unknown IDs.
* Global unlimited embossments -- allows all embossments to be stacked with no restrictions.
* Replace "reinforced" with a modified version -- the default Tinkers' version is hardcoded at a 20% chance per level; replacing it allows you to change this.

It is recommended that modpack authors take a look at these options before writing a mutation configuration.

## Example Configuration

This configuration does the following:
* The haste modifier becomes cyan in colour.
* The haste modifier requires 128 units of material per level.
* The haste modifier uses one gold ingot or equivalent for a unit of material.
* The haste modifier stacks up to 10 times
* The paper and cactus embossments can be applied on top of other embossments.
    * Note that order matters! Applying paper first means that other embossments (aside from cactus) can no longer be applied!

```json
[
  {
    "modifier": "haste",
    "mutations": [
      {
        "type": "colour",
        "value": "00FFFF"
      },
      {
        "type": "per_level",
        "value": 128
      },
      {
        "type": "material",
        "value": [
          {
            "type": "ore",
            "ore": "ingotGold"
          },
          {
            "type": "ore",
            "ore": "blockGold",
            "value": 9
          },
          {
            "type": "ore",
            "ore": "nuggetGold",
            "amount": 9
          }
        ]
      },
      {
        "type": "max_level",
        "value": 10
      }
    ]
  },
  {
    "modifiers": [
      "extratraitpaperwritable1",
      "extratraitpaperwritable1writable2",
      "extratraitpaperwritable2",
      "extratraitcactusprickly"
    ],
    "mutations": [
      {
        "type": "unlimited_emboss"
      }
    ]
  }
]

```

## Construct's Armoury Integration

Construct's Armoury modifiers and traits can be modified in exactly the same way as normal Tinkers' modifiers. Create a mutation config called `tconmodmod_conarm.json` in your config directory and you're good to go.

A couple other interesting options are also available in the TMM configuration file for Construct's Armoury users. You're encouraged to take a look at those too.

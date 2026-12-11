# Minecraft Stacks (Expandable Inventory Slots)

A Fabric mod for **Minecraft 26.2** that expands every main player inventory slot with 5 additional sub-slots (180 extra slots total), accessible directly inside any container screen.

## Features

- **5 Sub-Slots per Inventory Slot**: Each of the 36 main player inventory slots (`0–35`) has 5 dedicated sub-slots, expanding total inventory capacity by 5x.
- **Preview & Freeze UX**:
  - **Preview Mode**: Hover over any player inventory slot in a container screen (player inventory, chest, crafting table, etc.) to preview its 5 sub-slots next to the slot.
  - **Freeze / Lock Mode**: Hold **`S`** while hovering over a slot to lock its 5 sub-slots in place, allowing you to move your cursor onto the sub-slots to interact with them. Release **`S`** to unlock.
- **Full Slot Interactions**:
  - **Left-Click**: Place, pick up, swap, or merge stacks.
  - **Right-Click**: Pick up half a stack or place a single item.
  - **Shift-Click**: Quick-move items from a sub-slot into the main inventory.
  - **Tooltips**: Hovering over items in sub-slots displays their standard item tooltips.
- **Persistence & Multiplayer Sync**:
  - Saved and loaded with player data (`ExtendedInventorySlots`).
  - Drops stored items on death and preserves them when player inventory is copied/cloned.
  - Synchronized between server and client using custom Fabric networking payloads (`SyncExtendedInventoryPayload`, `ClickSubSlotPayload`).

## Requirements

- **Minecraft**: `26.2`
- **Fabric Loader**: `>=0.19.3`
- **Fabric API**: `0.154.2+26.2`
- **Java**: `25`

## Building from Source

1. Clone this repository.
2. Run Gradle to build the mod jar:
   ```bash
   # Linux / macOS
   ./gradlew build

   # Windows
   .\gradlew.bat build
   ```
3. The compiled mod jar will be output to `build/libs/modid-1.0.0.jar`.

## Installation

1. Install **Fabric Loader 0.19.3+** for **Minecraft 26.2**.
2. Place **Fabric API** (`0.154.2+26.2`) and the built mod jar into your Minecraft `mods/` folder.

## License

This project is licensed under the **CC0-1.0** license — see [LICENSE](LICENSE) for details.

package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InventoryUnit {

    PIECE("Piece (pc)", "pc", "pcs"),
    SLICE("Slice", "slice", "slices"),
    GRAM("Gram (g)", "g", "g"),
    KILOGRAM("Kilogram (kg)", "kg", "kg"),
    LITER("Liter (L)", "L", "L"),
    MILLILITER("Milliliter (ml)", "ml", "ml"),
    BOTTLE("Bottle (btl)", "btl", "btls"),
    BOX("Box", "box", "boxes"),
    SACK("Sack (sk)", "sk", "sacks"),
    PACK("Pack", "pack", "packs"),
    COMBO("Combo/Set (set)", "set", "sets");

    private final String description;
    private final String abbreviation;
    private final String pluralAbbreviation;
}
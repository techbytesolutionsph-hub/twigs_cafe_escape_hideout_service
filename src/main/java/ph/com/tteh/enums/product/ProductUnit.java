package ph.com.tteh.enums.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductUnit {

    PIECE("Piece (pc)"),
    GRAM("Gram (g)"),
    KILOGRAM("Kilogram (kg)"),
    LITER("Liter (L)"),
    MILLILITER("Milliliter (ml)"),
    BOTTLE("Bottle (btl)"),
    BOX("Box"),
    SACK("Sack (sk)"),
    PACK("Pack"),
    COMBO("Combo/Set (set)");

    private final String description;
}
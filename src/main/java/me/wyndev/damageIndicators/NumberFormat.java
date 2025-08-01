package me.wyndev.damageIndicators;

import java.util.function.Function;

public enum NumberFormat {

    COMMAS(Utils::formatWithCommas),
    BIG(Utils::formatWithBigSuffix),
    RAW((number) -> "" + number)
    ;

    private final Function<Double, String> formattingFunction;

    NumberFormat(Function<Double, String> formattingFunction) {
        this.formattingFunction = formattingFunction;
    }

    public String format(Double d) { return formattingFunction.apply(d); }

}

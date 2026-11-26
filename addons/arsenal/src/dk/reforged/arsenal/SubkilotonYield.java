package dk.reforged.arsenal;

import java.math.BigDecimal;
import java.util.OptionalInt;

/** Backwards-compatible extension of Incoming 3.13's integer Loadout.Nuke.
 * Positive 1..1000 keeps its original meaning. The reserved -1..-99 encodes
 * hundredths of a kiloton, ONLY inside the native loadout/codec. Decode at every
 * physical and presentation boundary; never feed a sentinel to the blast model.
 * Keeping this value in the record preserves native equality, review/key snapshots,
 * saved items, entity NBT and packets without an out-of-band per-player override. */
public final class SubkilotonYield {
    private SubkilotonYield(){}
    public static boolean fractional(int value){return value<=-1&&value>=-99;}
    public static int canonical(int value){return fractional(value)?value:Math.clamp(value,1,1000);}
    public static double kt(int encoded){return fractional(encoded)?-encoded/100.0:canonical(encoded);}
    /** Only for callsites immediately converting Loadout.Nuke.yieldKt() to double. */
    public static double loadoutArgument(double encoded){
        if(!Double.isFinite(encoded)||encoded!=Math.rint(encoded)||encoded<Integer.MIN_VALUE||encoded>Integer.MAX_VALUE)
            throw new IllegalArgumentException("Invalid encoded nuclear loadout yield");
        return kt((int)encoded);
    }
    public static String number(double kt){
        if(!Double.isFinite(kt)||kt<=0)throw new IllegalArgumentException("Invalid physical nuclear yield");
        return BigDecimal.valueOf(kt).stripTrailingZeros().toPlainString();
    }
    public static String input(int encoded){return number(kt(encoded));}
    public static OptionalInt parse(String text,int serverCap){
        if(text==null||text.isEmpty()||text.length()>8||!text.matches("[0-9]+(?:[.,][0-9]{1,2})?"))return OptionalInt.empty();
        try{
            BigDecimal value=new BigDecimal(text.replace(',','.'));
            int cap=Math.min(1000,serverCap);
            if(value.compareTo(new BigDecimal("0.01"))<0||value.compareTo(BigDecimal.valueOf(cap))>0)return OptionalInt.empty();
            if(value.compareTo(BigDecimal.ONE)<0)return OptionalInt.of(-value.movePointRight(2).intValueExact());
            return OptionalInt.of(value.intValueExact());
        }catch(ArithmeticException|NumberFormatException e){return OptionalInt.empty();}
    }
    public static boolean editable(String text){return text.length()<=8&&text.matches("[0-9]*(?:[.,][0-9]{0,2})?");}
}

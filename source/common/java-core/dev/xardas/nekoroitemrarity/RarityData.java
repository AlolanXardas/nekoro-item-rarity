package dev.xardas.nekoroitemrarity;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What an item rolled: its tier, the tier's name color (-1 = keep the vanilla color), the tier's base multiplier and
 * the rolled stats. The attribute modifiers themselves are written into the item's attribute_modifiers component when
 * it is rolled; durability and arrow damage are read from here.
 */
public record RarityData(String tier, int color, double base, List<Roll> rolls) {
    public record Roll(String stat, double value) {
        public static final Codec<Roll> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("stat").forGetter(Roll::stat),
                Codec.DOUBLE.fieldOf("value").forGetter(Roll::value)).apply(i, Roll::new));
        public static final StreamCodec<ByteBuf, Roll> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Roll::stat, ByteBufCodecs.DOUBLE, Roll::value, Roll::new);
    }

    public static final Codec<RarityData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("tier").forGetter(RarityData::tier),
            Codec.INT.optionalFieldOf("color", -1).forGetter(RarityData::color),
            Codec.DOUBLE.optionalFieldOf("base", 1.0).forGetter(RarityData::base),
            Roll.CODEC.listOf().optionalFieldOf("rolls", List.of()).forGetter(RarityData::rolls)).apply(i, RarityData::new));

    public static final StreamCodec<ByteBuf, RarityData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, RarityData::tier,
            ByteBufCodecs.INT, RarityData::color,
            ByteBufCodecs.DOUBLE, RarityData::base,
            Roll.STREAM_CODEC.apply(ByteBufCodecs.list()), RarityData::rolls,
            RarityData::new);

    /** The rolled value of a stat, 0 when it did not roll. */
    public double value(String stat) {
        double sum = 0;
        for (Roll roll : rolls) if (roll.stat().equals(stat)) sum += roll.value();
        return sum;
    }
}

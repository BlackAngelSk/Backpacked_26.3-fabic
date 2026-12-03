package com.mrcrayfish.backpacked.common.augment;

import com.mojang.serialization.Codec;
import com.mrcrayfish.backpacked.core.ModRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

@SuppressWarnings("unchecked")
public interface Augment<T extends Augment<T>>
{
    Codec<Augment<?>> CODEC = AugmentType.CODEC.dispatch(Augment::type, AugmentType::codec);
    StreamCodec<RegistryFriendlyByteBuf, Augment<?>> STREAM_CODEC = StreamCodec.of((buf, augment) -> {
        Identifier.STREAM_CODEC.encode(buf, augment.type().id());
        ((StreamCodec<RegistryFriendlyByteBuf, Augment<?>>) augment.type().streamCodec()).encode(buf, augment);
    }, buf -> {
        Identifier id = buf.readIdentifier();
        AugmentType<?> type = ModRegistries.AUGMENT_TYPES.getValue(id);
        if(type == null)
            throw new IllegalStateException("Unknown augment type " + id);
        return type.streamCodec().decode(buf);
    });

    AugmentType<T> type();

    /**
     * Whether multiple copies of this augment may be equipped in different bays. Stackable
     * augments bypass the uniqueness check when placed into a bay.
     *
     * @return true if this augment can be equipped multiple times
     */
    default boolean stackable()
    {
        return false;
    }

    /**
     * The maximum amount of copies of this augment that provide an active effect at once. Only
     * relevant for stackable augments; attempting to equip more copies than this is prevented.
     *
     * @return the maximum amount of active copies
     */
    default int maxStackCount()
    {
        return 3;
    }

    default T onUpdate(ServerPlayer player, Augment<?> current)
    {
        return (T) this;
    }
}

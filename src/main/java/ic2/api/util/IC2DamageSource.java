package ic2.api.util;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

public final class IC2DamageSource extends DamageSource {
   public static final ResourceKey<DamageType> ELECTRICITY_KEY = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("ic2", "electricity"));
   public static final ResourceKey<DamageType> NUKE_KEY = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("ic2", "nuke"));
   public static final ResourceKey<DamageType> RADIATION_KEY = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("ic2", "radiation"));

   public static final CustomDamageTypeHolder ELECTRICITY_HOLDER = new CustomDamageTypeHolder(ELECTRICITY_KEY, new DamageType("electricity", 0.1F));
   public static final CustomDamageTypeHolder NUKE_HOLDER = new CustomDamageTypeHolder(NUKE_KEY, new DamageType("nuke", 0.5F));
   public static final CustomDamageTypeHolder RADIATION_HOLDER = new CustomDamageTypeHolder(RADIATION_KEY, new DamageType("radiation", 0.0F));

   public static final IC2DamageSource ELECTRICITY = new IC2DamageSource(ELECTRICITY_HOLDER);
   public static final IC2DamageSource NUKE = new IC2DamageSource(NUKE_HOLDER);
   public static final IC2DamageSource RADIATION = new IC2DamageSource(RADIATION_HOLDER);

   Entity source;

   private IC2DamageSource(Holder<DamageType> holder) {
      super(holder);
   }

   private IC2DamageSource(Holder<DamageType> holder, Entity source) {
      super(holder, source);
      this.source = source;
   }

   public static IC2DamageSource newShockDamage(Entity entity) {
      return new IC2DamageSource(ELECTRICITY_HOLDER, entity);
   }

   public static void initRegistry(RegistryAccess access) {
      ELECTRICITY_HOLDER.resolve(access);
      NUKE_HOLDER.resolve(access);
      RADIATION_HOLDER.resolve(access);
   }

   @Override
   public Entity getEntity() {
      return this.source != null ? this.source : super.getEntity();
   }

   public static class CustomDamageTypeHolder implements Holder<DamageType> {
      private final ResourceKey<DamageType> key;
      private final DamageType fallback;
      private Holder<DamageType> resolved;

      public CustomDamageTypeHolder(ResourceKey<DamageType> key, DamageType fallback) {
         this.key = key;
         this.fallback = fallback;
      }

      public void resolve(RegistryAccess access) {
         if (access != null) {
            access.registry(Registries.DAMAGE_TYPE).ifPresent(reg -> {
               this.resolved = reg.getHolder(this.key).orElse(null);
            });
         }
      }

      @Override
      public DamageType value() {
         return this.resolved != null ? this.resolved.value() : this.fallback;
      }

      @Override
      public boolean isBound() {
         return true;
      }

      @Override
      public boolean is(ResourceLocation id) {
         return this.key.location().equals(id);
      }

      @Override
      public boolean is(ResourceKey<DamageType> otherKey) {
         return this.key.equals(otherKey);
      }

      @Override
      public boolean is(Predicate<ResourceKey<DamageType>> filter) {
         return filter.test(this.key);
      }

      @Override
      public boolean is(TagKey<DamageType> tag) {
         return this.resolved != null && this.resolved.is(tag);
      }

      @Override
      public Stream<TagKey<DamageType>> tags() {
         return this.resolved != null ? this.resolved.tags() : Stream.empty();
      }

      @Override
      public Either<ResourceKey<DamageType>, DamageType> unwrap() {
         return Either.left(this.key);
      }

      @Override
      public Optional<ResourceKey<DamageType>> unwrapKey() {
         return Optional.of(this.key);
      }

      @Override
      public Kind kind() {
         return Kind.REFERENCE;
      }

      @Override
      public boolean canSerializeIn(HolderOwner<DamageType> owner) {
         return true;
      }
   }
}

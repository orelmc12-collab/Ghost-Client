package net.ghost.client.mixin;

import net.ghost.client.module.impl.render.character.CharacterHolder;
import net.ghost.client.module.impl.render.character.WornCharacter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10055;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(class_10055.class)
public abstract class MixinCharacterAvatarRenderState implements CharacterHolder {
   @Unique
   private WornCharacter ghost$character;
   @Unique
   private float ghost$seat;

   @Override
   public WornCharacter ghost$character() {
      return this.ghost$character;
   }

   @Override
   public void ghost$setCharacter(WornCharacter character) {
      this.ghost$character = character;
   }

   @Override
   public float ghost$seat() {
      return this.ghost$seat;
   }

   @Override
   public void ghost$setSeat(float knee) {
      this.ghost$seat = knee;
   }
}

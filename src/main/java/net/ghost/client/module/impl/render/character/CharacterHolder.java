package net.ghost.client.module.impl.render.character;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface CharacterHolder {
   WornCharacter ghost$character();

   void ghost$setCharacter(WornCharacter var1);

   float ghost$seat();

   void ghost$setSeat(float var1);
}

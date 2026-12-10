package org.delcom.ifs25017springbootkopicraft.domain.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRecipe;
import java.util.List;

/** Port AI: resep seduh dari prompt/profil batch. */
public interface IBrewAiService {
    List<AiGeneratedRecipe> generateRecipes(String prompt);
}

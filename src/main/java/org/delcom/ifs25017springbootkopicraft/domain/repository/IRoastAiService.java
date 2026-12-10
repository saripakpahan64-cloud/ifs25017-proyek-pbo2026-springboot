package org.delcom.ifs25017springbootkopicraft.domain.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.AiGeneratedRoastProfile;
import java.util.List;

/** Port AI: saran profil roasting dari deskripsi biji. */
public interface IRoastAiService {
    List<AiGeneratedRoastProfile> generateProfiles(String prompt);
}

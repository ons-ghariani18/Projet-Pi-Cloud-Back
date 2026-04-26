package com.PodCarthage.FlexBidaya.Repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.PodCarthage.FlexBidaya.Entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Recherche pour l'authentification
    Optional<User> findByUsername(String username);

    // Modification CRUCIALE : passage en Optional pour supporter la logique hybride
    Optional<User> findByEmail(String email);

    // Vérifications d'unicité (Inscription)
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);

    // Gestion du mot de passe oublié
    Optional<User> findByResetToken(String resetToken);

    // Utilitaires
    boolean existsByPassword(String password);

    // Note : findById(Long id) est déjà hérité de JpaRepository,
    // pas besoin de le redéfinir sauf pour changer le type de retour.
}

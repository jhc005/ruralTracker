package com.ruraltracker.usuario;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByAuthUserId(UUID authUserId);

    // Atómico: dos peticiones simultáneas en el primer login no chocan
    @Modifying(clearAutomatically = true)
    @Query(value = """
            insert into usuario (auth_user_id, email) values (:authUserId, :email)
            on conflict (auth_user_id) do update set email = excluded.email
            """, nativeQuery = true)
    void crearOActualizar(UUID authUserId, String email);
}

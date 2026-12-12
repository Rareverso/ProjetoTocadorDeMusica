package com.mycompany.projetotocadordemusica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArquivoMusicaRepository extends JpaRepository<ArquivoMusica, Long>{//herda de um se=istema do springboot
    
}

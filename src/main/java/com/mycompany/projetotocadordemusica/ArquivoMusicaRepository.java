package com.mycompany.projetotocadordemusica;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ArquivoMusicaRepository extends JpaRepository<ArquivoMusica, Long>{//herda de um se=istema do springboot
    boolean existsByNome(String nome);

    @Query("select distinct musica.nome from ArquivoMusica musica where musica.nome is not null and musica.dados is not null")
    List<String> listarNomes();
}

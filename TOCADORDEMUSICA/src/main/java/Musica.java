
public class Musica {
   // Informaçoes da musica
    private String nome;
    private String caminho;
    private String formato;
    //construtor da classe 
    public Musica(String nome, String caminho, String formato) {
        this.nome = nome;
        this.caminho = caminho;
        this.formato = formato;
    }
    //retorna o nome da musica
    public String getNome() {
        return nome;
    }
   //retorna o caminho do arquivo
    public String getCaminho() {
        return caminho;
    }
    //retorna o formato da musica
    public String getFormato() {
        return formato;
    }
} //fim da classe Musica
    


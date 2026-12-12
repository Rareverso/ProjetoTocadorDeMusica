# PlayIt

## Como rodar no NetBeans

1. Use o **JDK 21** e abra a pasta que contém o `pom.xml` em **Arquivo > Abrir Projeto**.
2. Na primeira abertura, fique online para o Maven baixar as dependências. Depois, clique com o botão direito no projeto **PlayIt** e selecione **Limpar e Construir**.
3. Clique em **Executar Projeto** (F6). Se o NetBeans pedir a classe principal, selecione `com.mycompany.projetotocadordemusica.Main`.

O nome **PlayIt** aparece no NetBeans e no JAR. O identificador Maven `ProjetoTocadorDeMusica` ainda pode aparecer nos logs.

O Maven fornece o JAR Java que contém os imports `org.freedesktop.gstreamer`. Se eles aparecerem em vermelho, verifique a primeira mensagem de resolução de dependências na saída de **Limpar e Construir**. No Windows a reprodução usa o áudio do Java. A instalação nativa do GStreamer 1.x com PulseAudio serve apenas para a saída alternativa no Linux.

## Como rodar sem NetBeans

Com o Java 21 e o Maven, use os comandos abaixo na pasta do `pom.xml`.

```sh
mvn clean package
java -jar target/PlayIt.jar
```

Se você já recebeu o `PlayIt.jar`, basta ter o Java 21 e rodar `java -jar PlayIt.jar` na pasta do arquivo.

## Banco de dados

Por padrão, o PlayIt cria `PlayIt/banco-dados/playit.mv.db` na pasta do usuário. As contas e músicas gravadas nesse banco ficam no computador. Se você usava uma conta do banco compartilhado, crie uma conta local ou configure o banco compartilhado.

Para acessar o PostgreSQL compartilhado, defina `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` no ambiente antes de abrir o aplicativo. A URL deve começar com `jdbc:postgresql://` e incluir os parâmetros exigidos pelo servidor.

## Como usar

Na primeira vez, digite um nome e uma senha e clique em **Criar conta**. Depois é só entrar.

No primeiro acesso, a faixa **Rickroll** que vem no JAR aparece em **Exemplos do PlayIt**, dentro de `MusicasPlayIt`. Ela toca mesmo sem internet. Se você apagar o exemplo, o aplicativo respeita a remoção nas próximas aberturas.

Se aparecer a opção de baixar a biblioteca, você pode baixar as músicas que já estão no banco. Também dá pra escolher uma pasta do seu computador ou clicar em **Adicionar musica**.

Escolha uma música na lista e aperte **Play**. Pra ir direto pra sua parte favorita, arraste a bolinha na barra de tempo. A barra do lado do Play controla o volume.

Se você marcar a reprodução automática, a próxima música começa 5 segundos depois que a outra acaba.

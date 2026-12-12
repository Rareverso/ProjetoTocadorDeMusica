package com.mycompany.projetotocadordemusica;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Regras centralizadas para nomes de usuario do PlayIt.
 *
 * Permitidos: letras Unicode, numeros ASCII de 0 a 9 e espacos comuns.
 * Bloqueados: pontuacao, simbolos, emojis, controles, nomes longos e termos
 * ofensivos reconhecidos pela lista de moderacao.
 *
 * A moderacao reduz disfarces comuns (acentos, letras visualmente semelhantes,
 * substituicoes numericas e repeticao de letras), mas nenhuma lista automatica
 * consegue reconhecer todos os palavroes de todos os idiomas ou contextos.
 */
public final class ValidadorPerfil {

    public static final int TAMANHO_MAXIMO = 100;

    private static final Set<String> PALAVRAS_BLOQUEADAS = criarLista(
            // Portugues
            "caralho", "porra", "foda", "foder", "fodido", "fodida",
            "merda", "bosta", "buceta", "arrombado", "arrombada", "cuzao", "fdp",
            "desgraca", "filhodaputa", "filhadaputa",
            // Ingles
            "fuck", "fucking", "fucked", "fucker", "motherfucker",
            "shit", "bullshit", "bitch", "bastard", "asshole",
            "cocksucker", "dickhead", "slut", "whore", "shithead",
            "wanker", "twat", "bollocks", "piss",
            // Espanhol
            "mierda", "joder", "jodido", "coño", "puta", "puto",
            "cabron", "pendejo", "gilipollas", "chingar", "chingada",
            "culo",
            "chingado", "maricon", "hijodeputa", "hijaputa",
            // Frances
            "merde", "putain", "connard", "connasse", "salope",
            "encule", "enculer", "foutre", "bordel",
            // Alemao
            "scheisse", "arschloch", "fick", "ficken", "fotze", "hurensohn",
            "wichser", "schwanz",
            // Italiano
            "cazzo", "stronzo", "stronza", "puttana", "vaffanculo",
            "minchia", "merda", "figliodiputtana", "coglione",
            // Variantes escritas com numeros ou letras trocadas
            "fuk", "fack", "phuck", "sh1t", "b1tch", "p0rra", "m3rd4",
            "c4r4lh0", "pu7a", "pu70"
    );

    /* Termos curtos/ambíguos: bloqueados somente como palavra completa. */
    private static final Set<String> SOMENTE_PALAVRA_COMPLETA = criarLista(
            "fdp", "ass", "puta", "puto", "culo", "fick", "fuk"
    );

    /* Expressões compostas armazenadas sem espacos apos a normalizacao. */
    private static final Set<String> EXPRESSOES_BLOQUEADAS = criarLista(
            "sonofabitch", "sonofawhore", "filhodaputa", "filhadaputa",
            "hijodeputa", "hijaputa", "filsdepute", "figliodiputtana",
            "vaffanculo"
    );

    private ValidadorPerfil() {
        // Classe utilitaria: nao deve ser instanciada.
    }

    private static Set<String> criarLista(String... termos) {
        return new HashSet<>(Arrays.asList(termos));
    }

    /** Normaliza Unicode e remove apenas espacos das extremidades. */
    public static String normalizar(String perfil) {
        if (perfil == null) {
            return null;
        }
        return Normalizer.normalize(perfil.trim(), Normalizer.Form.NFC);
    }

    /** Valida um nome completo, pronto para cadastro ou login. */
    public static boolean ehValido(String perfil) {
        String nome = normalizar(perfil);
        if (nome == null || nome.isEmpty()) {
            return false;
        }

        int quantidade = nome.codePointCount(0, nome.length());
        return quantidade <= TAMANHO_MAXIMO
                && contemSomenteCaracteresPermitidos(nome)
                && !contemTermoBloqueado(nome);
    }

    /**
     * Valida o conteudo temporario do campo durante a digitacao.
     * O campo pode ficar vazio enquanto o usuario ainda esta digitando.
     */
    public static boolean permiteEdicao(String perfil) {
        if (perfil == null || perfil.isEmpty()) {
            return true;
        }

        String nome = Normalizer.normalize(perfil, Normalizer.Form.NFC);
        int quantidade = nome.codePointCount(0, nome.length());

        return quantidade <= TAMANHO_MAXIMO
                && contemSomenteCaracteresPermitidos(nome)
                && !contemTermoBloqueado(nome);
    }

    /** Texto seguro para mensagens de erro, sem alterar o nome original. */
    public static String mensagemRegra() {
        return "Use de 1 a " + TAMANHO_MAXIMO
                + " caracteres, somente letras, numeros e espacos."
                + " Pontuacao, simbolos, emojis e termos ofensivos nao sao permitidos.";
    }

    private static boolean contemSomenteCaracteresPermitidos(String nome) {
        boolean letraAnterior = false;

        for (int indice = 0; indice < nome.length();) {
            int caractere = nome.codePointAt(indice);
            indice += Character.charCount(caractere);

            if (Character.isLetter(caractere)) {
                letraAnterior = true;
                continue;
            }

            if (caractere >= '0' && caractere <= '9') {
                letraAnterior = false;
                continue;
            }

            // Somente o espaco comum e permitido entre partes do nome.
            if (caractere == ' ') {
                letraAnterior = false;
                continue;
            }

            int tipo = Character.getType(caractere);
            boolean marcaCombinante = tipo == Character.NON_SPACING_MARK
                    || tipo == Character.COMBINING_SPACING_MARK
                    || tipo == Character.ENCLOSING_MARK;

            // Permite marcas Unicode de acento somente depois de uma letra.
            if (marcaCombinante && letraAnterior) {
                continue;
            }

            // Pontuacao, simbolos, emojis, controles e espacos especiais falham.
            return false;
        }

        return true;
    }

    private static boolean contemTermoBloqueado(String nome) {
        String normalizado = normalizarParaModeracao(nome);
        if (contemTermoBloqueadoNormalizado(normalizado)) {
            return true;
        }

        // Tambem verifica um possivel sufixo numerico (ex.: palavra123),
        // sem perder numeros internos que podem ser substituicoes de letras.
        String semNumerosFinais = nome.replaceAll("([\\p{L}]+)[0-9]+(?= |$)", "$1");
        String normalizadoSemNumeros = normalizarParaModeracao(semNumerosFinais);
        return !normalizadoSemNumeros.equals(normalizado)
                && contemTermoBloqueadoNormalizado(normalizadoSemNumeros);
    }

    private static boolean contemTermoBloqueadoNormalizado(String normalizado) {
        if (normalizado.isEmpty()) {
            return false;
        }

        String[] palavras = normalizado.split(" +");
        StringBuilder sequenciaDeLetrasSeparadas = new StringBuilder();
        for (String palavra : palavras) {
            if (palavra.isEmpty()) {
                continue;
            }

            String reduzida = reduzirRepeticoes(palavra);
            if (ehPalavraBloqueada(palavra) || ehPalavraBloqueada(reduzida)) {
                return true;
            }

            // Junta apenas grupos formados por letras isoladas: "f u c k".
            if (palavra.codePointCount(0, palavra.length()) == 1
                    && Character.isLetter(palavra.codePointAt(0))) {
                sequenciaDeLetrasSeparadas.append(palavra);
            } else {
                if (ehPalavraBloqueada(sequenciaDeLetrasSeparadas.toString())) {
                    return true;
                }
                sequenciaDeLetrasSeparadas.setLength(0);
            }
        }
        if (ehPalavraBloqueada(sequenciaDeLetrasSeparadas.toString())) {
            return true;
        }

        // Detecta expressoes mesmo quando alguem intercala espacos entre letras.
        String semEspacos = normalizado.replace(" ", "");
        String semRepeticoes = reduzirRepeticoes(semEspacos);
        for (String expressao : EXPRESSOES_BLOQUEADAS) {
            if (semEspacos.contains(expressao) || semRepeticoes.contains(expressao)) {
                return true;
            }
        }

        // Detecta palavroes mais longos disfarçados como parte de um unico termo.
        for (String palavraBloqueada : PALAVRAS_BLOQUEADAS) {
            if (palavraBloqueada.length() < 5
                    || SOMENTE_PALAVRA_COMPLETA.contains(palavraBloqueada)) {
                continue;
            }
            if (semEspacos.contains(palavraBloqueada)
                    || semRepeticoes.contains(palavraBloqueada)) {
                return true;
            }
        }

        return false;
    }

    private static boolean ehPalavraBloqueada(String palavra) {
        if (PALAVRAS_BLOQUEADAS.contains(palavra)
                || SOMENTE_PALAVRA_COMPLETA.contains(palavra)) {
            return true;
        }

        // Uma diferenca pequena em termos longos pode ser uma tentativa de disfarce.
        // O limite de tamanho reduz falsos positivos em nomes curtos.
        if (palavra.codePointCount(0, palavra.length()) >= 6) {
            for (String termo : PALAVRAS_BLOQUEADAS) {
                if (termo.codePointCount(0, termo.length()) >= 6
                        && distanciaNoMaximoUm(palavra, termo)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean distanciaNoMaximoUm(String a, String b) {
        int[] primeiro = a.codePoints().toArray();
        int[] segundo = b.codePoints().toArray();
        if (Math.abs(primeiro.length - segundo.length) > 1) {
            return false;
        }

        int i = 0;
        int j = 0;
        int diferencas = 0;
        while (i < primeiro.length && j < segundo.length) {
            if (primeiro[i] == segundo[j]) {
                i++;
                j++;
                continue;
            }
            if (++diferencas > 1) {
                return false;
            }
            if (primeiro.length > segundo.length) {
                i++;
            } else if (segundo.length > primeiro.length) {
                j++;
            } else {
                i++;
                j++;
            }
        }
        if (i < primeiro.length || j < segundo.length) {
            diferencas++;
        }
        return diferencas <= 1;
    }

    /**
     * Remove acentos, converte caracteres visualmente semelhantes e aplica
     * substituicoes numericas comuns usadas para disfarcar termos ofensivos.
     */
    private static String normalizarParaModeracao(String texto) {
        // Preserva o "ñ" para nao confundir a palavra espanhola ofensiva "coño"
        // com "cono", que e uma palavra comum e pode ser um nome legitimo.
        String protegido = texto.toLowerCase(Locale.ROOT).replace('ñ', '\uE000');
        String decomposicao = Normalizer.normalize(protegido, Normalizer.Form.NFKD);
        StringBuilder resultado = new StringBuilder();

        for (int indice = 0; indice < decomposicao.length();) {
            int original = decomposicao.codePointAt(indice);
            indice += Character.charCount(original);

            if (original == 0xE000) {
                resultado.append('ñ');
                continue;
            }

            int tipo = Character.getType(original);
            if (tipo == Character.NON_SPACING_MARK
                    || tipo == Character.COMBINING_SPACING_MARK
                    || tipo == Character.ENCLOSING_MARK) {
                continue;
            }

            int convertido = converterCaractereSemelhante(original);
            resultado.appendCodePoint(convertido);
        }

        return resultado.toString();
    }

    private static int converterCaractereSemelhante(int caractere) {
        return switch (caractere) {
            // Substituicoes numericas comuns (leet speak).
            case '0' -> 'o';
            case '1' -> 'i';
            case '2' -> 'z';
            case '3' -> 'e';
            case '4' -> 'a';
            case '5' -> 's';
            case '6' -> 'g';
            case '7' -> 't';
            case '8' -> 'b';
            case '9' -> 'g';

            // Letras cirilicas visualmente semelhantes a letras latinas.
            case 0x0430 -> 'a'; // а
            case 0x0435, 0x0451 -> 'e'; // е, ё
            case 0x043E -> 'o'; // о
            case 0x0440 -> 'p'; // р
            case 0x0441 -> 'c'; // с
            case 0x0445 -> 'x'; // х
            case 0x0443 -> 'y'; // у
            case 0x0456 -> 'i'; // і
            case 0x0458 -> 'j'; // ј
            case 0x043A -> 'k'; // к
            case 0x043C -> 'm'; // м
            case 0x0442 -> 't'; // т
            case 0x0432 -> 'b'; // в
            case 0x043D -> 'h'; // н
            case 0x0437 -> 'z'; // з
            case 0x0455 -> 's'; // ѕ

            // Letras gregas visualmente semelhantes a letras latinas.
            case 0x03B1 -> 'a'; // α
            case 0x03B2 -> 'b'; // β
            case 0x03B5 -> 'e'; // ε
            case 0x03B9 -> 'i'; // ι
            case 0x03BA -> 'k'; // κ
            case 0x03BF -> 'o'; // ο
            case 0x03C1 -> 'p'; // ρ
            case 0x03C4 -> 't'; // τ
            case 0x03C5 -> 'y'; // υ
            case 0x03C7 -> 'x'; // χ
            case 0x03BD -> 'v'; // ν
            case 0x03BC -> 'm'; // μ
            case 0x03C3, 0x03C2 -> 's'; // σ, ς
            default -> caractere;
        };
    }

    private static String reduzirRepeticoes(String texto) {
        StringBuilder resultado = new StringBuilder();
        int anterior = -1;

        for (int indice = 0; indice < texto.length();) {
            int atual = texto.codePointAt(indice);
            indice += Character.charCount(atual);

            if (atual != anterior) {
                resultado.appendCodePoint(atual);
                anterior = atual;
            }
        }

        return resultado.toString();
    }
}

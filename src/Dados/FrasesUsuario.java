package Dados;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FrasesUsuario {

    // Marcadores: {saudacao} vira "Bom dia", "Boa tarde", "Boa noite" ou "Boa madrugada"
    //             {nome}     vira o primeiro nome do usuário conectado
    // Mantenha as frases curtas (até uns 70 caracteres) para caberem na tela.

    // Só entram no sorteio se o usuário tiver nome
    private static final String[] COM_NOME = {
        "{saudacao}, {nome}!",
        "{saudacao}, {nome}! Qual vai ser a trilha de agora?",
        "{nome}, que tal descobrir uma música nova hoje?",
        "Que bom te ver por aqui, {nome}!",
        "{saudacao}! Hora de dar o play, {nome}.",
        "{nome}, o seu dia merece uma boa trilha sonora.",
        "{saudacao}, {nome}. A música certa está esperando por você."
    };

    // Valem para qualquer horário (podem usar {saudacao})
    private static final String[] GERAIS = {
        "{saudacao}! Que tal começar com uma música?",
        "Dê o play no seu melhor momento.",
        "Toda Lista conta uma história. Qual será a de hoje?",
        "Uma boa música muda o rumo do dia.",
        "Cada faixa é uma porta para uma lembrança.",
        "Monte uma Lista para cada humor.",
        "Seu dia, sua trilha sonora.",
        "Aumente o volume, diminua as preocupações."
    };

    // Frases que combinam com o período do dia
    private static final String[] MANHA = {
        "Comece o dia no ritmo certo.",
        "Uma manhã boa começa com a música certa."
    };

    private static final String[] TARDE = {
        "Uma pausa com boa música faz bem para a tarde.",
        "A tarde pede uma trilha leve."
    };

    private static final String[] NOITE = {
        "Hora de desacelerar com a trilha certa.",
        "A noite combina com aquela música que você ama."
    };

    private static final String[] MADRUGADA = {
        "A madrugada pede uma música especial.",
        "Acordado até tarde? A trilha certa faz companhia."
    };

    private static final Random RANDOM = new Random();
    private static String ultima = "";

    private FrasesUsuario() {
    }

    /** Sorteia uma frase, sem repetir a mesma duas vezes seguidas. */
    public static String sortear() {

        int hora = horaAtual();
        String nome = primeiroNome();

        List<String> candidatas = new ArrayList<>();

        for (String f : GERAIS) candidatas.add(f);
        for (String f : frasesDoPeriodo(hora)) candidatas.add(f);

        if (!nome.isEmpty()) {
            for (String f : COM_NOME) candidatas.add(f);
        }

        String escolhida;

        do {
            escolhida = candidatas.get(RANDOM.nextInt(candidatas.size()));
        } while (candidatas.size() > 1 && escolhida.equals(ultima));

        ultima = escolhida;

        return escolhida
                .replace("{saudacao}", saudacao(hora))
                .replace("{nome}", nome);
    }

    /** Para testar outros horários, troque temporariamente por um valor fixo (ex.: return 20;). */
    private static int horaAtual() {
        return LocalTime.now().getHour();
    }

    private static String saudacao(int hora) {
        if (hora >= 5 && hora < 12) return "Bom dia";
        if (hora >= 12 && hora < 18) return "Boa tarde";
        if (hora >= 18) return "Boa noite";
        return "Boa madrugada";            // 0h às 4h59
    }

    private static String[] frasesDoPeriodo(int hora) {
        if (hora >= 5 && hora < 12) return MANHA;
        if (hora >= 12 && hora < 18) return TARDE;
        if (hora >= 18) return NOITE;
        return MADRUGADA;
    }

    private static String primeiroNome() {
        String nome = SessaoUsuario.getNome();

        if (nome == null || nome.isBlank()) {
            return "";
        }

        return nome.trim().split("\\s+")[0];
    }
}
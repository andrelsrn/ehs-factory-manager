package com.fabrica.ehs.seguranca.acidente.dominio;

import java.util.List;
import java.util.Map;

public record AnaliseHolistica(
        String categoriaCausaRaiz,          // Ex: FATOR_HUMANO, FALHA_EQUIPAMENTO, PROCEDIMENTO, AMBIENTE
        List<String> cincoPorques,          // Lista sequencial dos 5 Porquês
        Map<String, String> ishikawa,       // Ex: {"maquina": "...", "metodo": "...", "meioAmbiente": "..."}
        String resumoAcoesCorretivas
) {}
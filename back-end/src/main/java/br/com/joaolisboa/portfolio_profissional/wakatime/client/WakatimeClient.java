package br.com.joaolisboa.portfolio_profissional.wakatime.client;

import br.com.joaolisboa.portfolio_profissional.wakatime.dto.AccountRange;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Range;

import java.time.LocalDate;
import java.util.List;

/** Acesso à WakaTime. Qualquer falha é lançada; nada é devolvido pela metade. */
public interface WakatimeClient {

    AccountRange accountRange();

    List<Day> summaries(LocalDate start, LocalDate end);

    /**
     * Se a WakaTime ainda está calculando o período. Não alimenta número, então é a exceção à regra acima:
     * uma falha é registrada e devolve false.
     */
    boolean syncing(Range range);
}

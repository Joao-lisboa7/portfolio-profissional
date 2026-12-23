package br.com.joaolisboa.portfolio_profissional.wakatime.client;

import br.com.joaolisboa.portfolio_profissional.wakatime.dto.AccountRange;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;

import java.time.LocalDate;
import java.util.List;

/** Acesso à WakaTime. Qualquer falha é lançada; nada é devolvido pela metade. */
public interface WakatimeClient {

    AccountRange accountRange();

    List<Day> summaries(LocalDate start, LocalDate end);

    class MissingKeyException extends IllegalStateException {
        public MissingKeyException() {
            super("WAKATIME_API_KEY ausente");
        }
    }
}

package br.com.joaolisboa.portfolio_profissional.wakatime.dto;

import java.time.LocalDate;
import java.util.List;

/** Resumo de um dia. As linhas são 0 onde a WakaTime não as envia. */
public record Day(LocalDate date, double totalSeconds, double codingSeconds, double aiCodingSeconds,
                  List<Item> languages, List<Item> projects, List<Item> editors,
                  List<Item> operatingSystems, List<Item> dependencies) {

    public record Item(String name, double totalSeconds, long aiAdditions, long humanAdditions) {
    }
}

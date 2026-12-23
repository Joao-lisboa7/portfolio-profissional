package br.com.joaolisboa.portfolio_profissional.wakatime.dto;

import java.time.LocalDate;
import java.time.ZoneId;

/** Primeiro dia com dados e fuso da conta WakaTime. */
public record AccountRange(LocalDate startDate, ZoneId timezone) {
}

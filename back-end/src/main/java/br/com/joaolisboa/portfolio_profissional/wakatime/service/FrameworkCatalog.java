package br.com.joaolisboa.portfolio_profissional.wakatime.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Lista curada de tecnologias. Só o rótulo vai para a resposta: os nomes crus das dependências nunca saem.
 *
 * <p>Um padrão casa quando o nome da dependência, em minúsculas, é igual a ele ou começa por ele seguido de
 * "." ou "/". O "-" não separa: um pacote com hífen precisa do próprio padrão, com o nome inteiro.
 * Para ajustar, edite só {@link #TECHNOLOGIES}, com os padrões em minúsculas.
 */
final class FrameworkCatalog {

    private static final List<Technology> TECHNOLOGIES = List.of(
            technology("Spring", "org.springframework", "springframework"),
            technology("JPA/Hibernate", "jakarta.persistence", "org.hibernate", "hibernate"),
            technology("JUnit", "org.junit", "junit"),
            technology("Bean Validation", "jakarta.validation"),
            technology("Mockito", "mockito", "org.mockito"),
            technology("Jackson", "fasterxml.jackson", "com.fasterxml.jackson", "tools.jackson"),
            technology("React", "react", "react-dom"),
            technology("React Router", "react-router", "react-router-dom"),
            technology("Tailwind CSS", "tailwindcss", "@tailwindcss"),
            technology("Vite", "vite", "@vitejs/plugin-react"),
            technology("Vitest", "vitest"),
            technology("shadcn/Radix", "radix-ui", "@radix-ui"),
            technology("i18next", "i18next", "react-i18next"),
            technology("Pandas", "pandas"),
            technology("NumPy", "numpy"),
            technology("FastAPI", "fastapi"),
            technology("Flask", "flask"),
            technology("Django", "django"),
            technology("Express", "express"),
            technology("Next.js", "next"),
            technology("Angular", "@angular"),
            technology("Vue", "vue"));

    private FrameworkCatalog() {
    }

    static Optional<String> recognize(String dependency) {
        String name = dependency.toLowerCase(Locale.ROOT);
        return TECHNOLOGIES.stream()
                .filter(t -> t.patterns().stream().anyMatch(p -> matches(name, p)))
                .map(Technology::label)
                .findFirst();
    }

    private static boolean matches(String name, String pattern) {
        return name.equals(pattern) || name.startsWith(pattern + ".") || name.startsWith(pattern + "/");
    }

    private static Technology technology(String label, String... patterns) {
        return new Technology(label, List.of(patterns));
    }

    private record Technology(String label, List<String> patterns) {
    }
}

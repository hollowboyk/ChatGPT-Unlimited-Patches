package dev.hollowboyk.chatgptpatches.modules.prompt

import java.util.Locale

/**
 * A reusable prompt template stored by this project.
 *
 * This catalog is a local utility foundation. It does not modify ChatGPT's UI,
 * call an AI service, or change account entitlements.
 */
data class PromptTemplate(
    val id: String,
    val title: String,
    val category: PromptCategory,
    val description: String,
    val content: String
) {
    /**
     * Returns the distinct placeholder keys used by this template, in order
     * of first appearance. Keys follow the format {{topic}}.
     */
    fun placeholderKeys(): Set<String> =
        PLACEHOLDER_PATTERN.findAll(content)
            .map { it.groupValues[1] }
            .toCollection(LinkedHashSet())

    /**
     * Returns placeholder keys that have no non-blank supplied value.
     * This lets a UI request only the information the template needs.
     */
    fun missingPlaceholderKeys(values: Map<String, String>): Set<String> =
        placeholderKeys().filterTo(LinkedHashSet()) { key ->
            values[key].isNullOrBlank()
        }

    /**
     * Replaces placeholders such as {{topic}} with supplied values.
     * Unknown or unsupplied placeholders are intentionally left untouched.
     */
    fun render(values: Map<String, String> = emptyMap()): String {
        var result = content
        for ((key, value) in values) {
            if (key.isNotBlank()) {
                result = result.replace("{{${key}}}", value)
            }
        }
        return result
    }

    /**
     * Renders the template only when every required placeholder has a value.
     * Returns null when one or more required values are missing or blank.
     */
    fun renderIfComplete(values: Map<String, String>): String? =
        if (missingPlaceholderKeys(values).isEmpty()) render(values) else null

    private companion object {
        val PLACEHOLDER_PATTERN = Regex("""\{\{([A-Za-z][A-Za-z0-9_]*)}}""")
    }
}

enum class PromptCategory(val label: String) {
    STUDY("Estudos"),
    WRITING("Escrita"),
    PROGRAMMING("Programação"),
    RESEARCH("Pesquisa"),
    DAILY("Dia a dia")
}

/**
 * Built-in Portuguese prompt catalog.
 *
 * IDs are stable so a future UI or storage layer can refer to templates
 * without depending on their display titles.
 */
object PromptCatalog {
    val all: List<PromptTemplate> = listOf(
        PromptTemplate(
            id = "study-explainer",
            title = "Explicar um assunto",
            category = PromptCategory.STUDY,
            description = "Aprenda um tema passo a passo.",
            content = "Explique {{topic}} em português claro, começando pelo básico. " +
                "Use exemplos práticos, destaque os conceitos importantes e termine com 3 perguntas para eu testar meu entendimento."
        ),
        PromptTemplate(
            id = "study-plan",
            title = "Plano de estudos",
            category = PromptCategory.STUDY,
            description = "Monte uma rotina de estudo realista.",
            content = "Crie um plano de estudos de {{duration}} para aprender {{topic}}. " +
                "Considere {{daily_time}} por dia, divida em etapas e inclua revisões e exercícios."
        ),
        PromptTemplate(
            id = "writing-improve",
            title = "Melhorar um texto",
            category = PromptCategory.WRITING,
            description = "Revise sem perder a intenção original.",
            content = "Revise o texto abaixo para melhorar clareza, gramática e fluidez. " +
                "Preserve meu estilo e significado. Depois, liste brevemente as principais alterações.\n\n{{text}}"
        ),
        PromptTemplate(
            id = "writing-ideas",
            title = "Gerar ideias",
            category = PromptCategory.WRITING,
            description = "Explore possibilidades para um projeto.",
            content = "Gere 10 ideias originais para {{project}}. " +
                "Para cada ideia, explique o conceito, o benefício e uma primeira ação simples para começar."
        ),
        PromptTemplate(
            id = "code-explain",
            title = "Explicar código",
            category = PromptCategory.PROGRAMMING,
            description = "Entenda um trecho de código.",
            content = "Explique este código para alguém que está aprendendo. " +
                "Descreva o que cada parte faz, o fluxo de execução e possíveis pontos de atenção.\n\n{{code}}"
        ),
        PromptTemplate(
            id = "code-debug",
            title = "Investigar um erro",
            category = PromptCategory.PROGRAMMING,
            description = "Organize a análise de um bug.",
            content = "Ajude a investigar este erro em {{language_or_tool}}. " +
                "Não invente causas: separe fatos de hipóteses, explique como confirmar cada hipótese e proponha uma correção segura.\n\nErro e contexto:\n{{error}}"
        ),
        PromptTemplate(
            id = "research-overview",
            title = "Visão geral de um tema",
            category = PromptCategory.RESEARCH,
            description = "Estruture uma pesquisa inicial.",
            content = "Prepare uma visão geral sobre {{topic}}. " +
                "Organize os conceitos centrais, controvérsias, limitações e perguntas em aberto. " +
                "Quando possível, indique fontes verificáveis e diferencie fatos de interpretações."
        ),
        PromptTemplate(
            id = "research-compare",
            title = "Comparar opções",
            category = PromptCategory.RESEARCH,
            description = "Compare alternativas com critérios claros.",
            content = "Compare {{option_a}} e {{option_b}} para o objetivo {{goal}}. " +
                "Use critérios explícitos, apresente vantagens e desvantagens e finalize com uma recomendação condicionada às prioridades."
        ),
        PromptTemplate(
            id = "daily-checklist",
            title = "Transformar objetivo em tarefas",
            category = PromptCategory.DAILY,
            description = "Quebre uma meta em passos executáveis.",
            content = "Transforme este objetivo em uma lista de tarefas pequenas e ordenadas: {{goal}}. " +
                "Destaque o primeiro passo, estime o esforço de cada etapa e aponte dependências."
        ),
        PromptTemplate(
            id = "daily-decision",
            title = "Ajudar numa decisão",
            category = PromptCategory.DAILY,
            description = "Analise uma decisão sem presumir a resposta.",
            content = "Ajude-me a analisar esta decisão: {{decision}}. " +
                "Liste opções, benefícios, riscos, informações que ainda faltam e consequências de curto e longo prazo. " +
                "Não decida por mim."
        )
    )

    fun findById(id: String): PromptTemplate? =
        all.firstOrNull { it.id == id }

    fun byCategory(category: PromptCategory): List<PromptTemplate> =
        all.filter { it.category == category }

    /**
     * Searches title, description, category label, and prompt body.
     * An empty query returns the full catalog.
     */
    fun search(query: String): List<PromptTemplate> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isEmpty()) return all

        return all.filter { template ->
            template.title.lowercase(Locale.ROOT).contains(normalizedQuery) ||
                template.description.lowercase(Locale.ROOT).contains(normalizedQuery) ||
                template.category.label.lowercase(Locale.ROOT).contains(normalizedQuery) ||
                template.content.lowercase(Locale.ROOT).contains(normalizedQuery)
        }
    }
}

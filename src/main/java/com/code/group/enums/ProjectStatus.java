package com.code.group.enums;

public enum ProjectStatus {
    EM_ANALISE("em análise", 0),
    ANALISE_REALIZADA("análise realizada", 1),
    ANALISE_APROVADA("análise aprovada", 2),
    INICIADO("iniciado", 3),
    PLANEJADO("planejado", 4),
    EM_ANDAMENTO("em andamento", 5),
    ENCERRADO("encerrado", 6),
    CANCELADO("cancelado", -1);

    private final String displayName;
    private final int order;

    ProjectStatus(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getOrder() {
        return order;
    }

    public static ProjectStatus fromDisplayName(String value) {
        for (ProjectStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status inválido: " + value);
    }

    public boolean canTransitionTo(ProjectStatus target) {
        if (target == CANCELADO) {
            return this != CANCELADO && this != ENCERRADO;
        }
        if (this == CANCELADO || this == ENCERRADO) {
            return false;
        }
        return target.order == this.order + 1;
    }
}
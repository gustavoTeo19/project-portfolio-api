package com.code.group.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectStatusTest {

    @Test
    void canTransitionTo_shouldFollowSequence() {
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.ANALISE_REALIZADA)).isTrue();
        assertThat(ProjectStatus.ANALISE_REALIZADA.canTransitionTo(ProjectStatus.ANALISE_APROVADA)).isTrue();
        assertThat(ProjectStatus.ANALISE_APROVADA.canTransitionTo(ProjectStatus.INICIADO)).isTrue();
        assertThat(ProjectStatus.INICIADO.canTransitionTo(ProjectStatus.PLANEJADO)).isTrue();
        assertThat(ProjectStatus.PLANEJADO.canTransitionTo(ProjectStatus.EM_ANDAMENTO)).isTrue();
        assertThat(ProjectStatus.EM_ANDAMENTO.canTransitionTo(ProjectStatus.ENCERRADO)).isTrue();
    }

    @Test
    void canTransitionTo_shouldPreventSkipping() {
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.ANALISE_APROVADA)).isFalse();
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.INICIADO)).isFalse();
        assertThat(ProjectStatus.ANALISE_REALIZADA.canTransitionTo(ProjectStatus.PLANEJADO)).isFalse();
    }

    @Test
    void canTransitionTo_canceledCanBeAppliedAnywhere() {
        assertThat(ProjectStatus.EM_ANALISE.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
        assertThat(ProjectStatus.INICIADO.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
        assertThat(ProjectStatus.EM_ANDAMENTO.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
        assertThat(ProjectStatus.PLANEJADO.canTransitionTo(ProjectStatus.CANCELADO)).isTrue();
    }

    @Test
    void canTransitionTo_encerradoCannotTransition() {
        assertThat(ProjectStatus.ENCERRADO.canTransitionTo(ProjectStatus.CANCELADO)).isFalse();
        assertThat(ProjectStatus.ENCERRADO.canTransitionTo(ProjectStatus.EM_ANALISE)).isFalse();
    }

    @Test
    void canTransitionTo_canceladoCannotTransition() {
        assertThat(ProjectStatus.CANCELADO.canTransitionTo(ProjectStatus.EM_ANALISE)).isFalse();
    }
}
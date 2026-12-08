package com.victorclossduarte.startupRush.service;

import com.victorclossduarte.startupRush.enums.BattleStatus;
import com.victorclossduarte.startupRush.model.BattleModel;
import com.victorclossduarte.startupRush.model.StartupBattleModel;
import com.victorclossduarte.startupRush.model.StartupModel;
import com.victorclossduarte.startupRush.repository.BattleRepository;
import com.victorclossduarte.startupRush.repository.StartupBattleRepository;
import com.victorclossduarte.startupRush.repository.StartupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BattleServiceTest {

    @Mock
    private BattleRepository battleRepository;
    @Mock
    private StartupRepository startupRepository;
    @Mock
    private StartupBattleRepository startupBattleRepository;

    @InjectMocks
    private BattleService battleService;

    private BattleModel battle;
    private StartupModel alpha;
    private StartupModel beta;
    private StartupBattleModel alphaInBattle;
    private StartupBattleModel betaInBattle;

    @BeforeEach
    void setUp() {
        alpha = startup(1, "Alpha");
        beta = startup(2, "Beta");

        battle = new BattleModel();
        battle.setId(10);
        battle.setStatus(BattleStatus.PENDENTE);

        alphaInBattle = participation(alpha, battle);
        betaInBattle = participation(beta, battle);
        battle.getParticipants().add(alphaInBattle);
        battle.getParticipants().add(betaInBattle);

        when(battleRepository.findById(10)).thenReturn(Optional.of(battle));
        when(startupRepository.findById(1)).thenReturn(Optional.of(alpha));
        when(startupRepository.findById(2)).thenReturn(Optional.of(beta));
        when(startupBattleRepository.findByStartupAndBattle(alpha, battle)).thenReturn(Optional.of(alphaInBattle));
        when(startupBattleRepository.findByStartupAndBattle(beta, battle)).thenReturn(Optional.of(betaInBattle));
        when(battleRepository.save(any(BattleModel.class))).thenAnswer(inv -> inv.getArgument(0));
        when(battleRepository.saveAndFlush(any(BattleModel.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void convincingPitchAddsSixPointsAndIsRecorded() {
        battleService.applyPitchConvincente(10, 1);

        assertThat(alpha.getPoints()).isEqualTo(76);
        assertThat(alpha.getGoodPitch()).isEqualTo(1);
        assertThat(alphaInBattle.getPitchConvincente()).isTrue();
    }

    @Test
    void negativeEventsSubtractTheRightAmounts() {
        battleService.applyProdutoComBugs(10, 1);
        battleService.applyInvestidorIrritado(10, 2);
        battleService.applyFakeNewsNoPitch(10, 2);

        assertThat(alpha.getPoints()).isEqualTo(66);
        assertThat(beta.getPoints()).isEqualTo(56);
    }

    @Test
    void sameEventCannotBeAppliedTwiceInOneBattle() {
        battleService.applyPitchConvincente(10, 1);

        assertThatThrownBy(() -> battleService.applyPitchConvincente(10, 1))
                .isInstanceOf(RuntimeException.class);
        assertThat(alpha.getPoints()).isEqualTo(76);
    }

    @Test
    void eventsAreRejectedAfterTheBattleIsFinished() {
        battle.setStatus(BattleStatus.FINALIZADA);

        assertThatThrownBy(() -> battleService.applyBoaTracaoUsuarios(10, 1))
                .isInstanceOf(RuntimeException.class);
        assertThat(alpha.getPoints()).isEqualTo(70);
    }

    @Test
    void higherScoreWinsAndGetsThirtyPointBonus() {
        battleService.applyPitchConvincente(10, 1);

        BattleModel result = battleService.finalizeBattle(10);

        assertThat(result.getStatus()).isEqualTo(BattleStatus.FINALIZADA);
        assertThat(result.getWinner()).isEqualTo(alpha);
        assertThat(result.getSharkFight()).isFalse();
        assertThat(alpha.getPoints()).isEqualTo(76 + 30);
        assertThat(alpha.getWins()).isEqualTo(1);
        assertThat(beta.getPoints()).isEqualTo(70);
    }

    @Test
    void tieIsDecidedByASharkFightWorthTwoExtraPoints() {
        BattleModel result = battleService.finalizeBattle(10);

        StartupModel winner = result.getWinner();
        assertThat(result.getSharkFight()).isTrue();
        assertThat(winner).isIn(alpha, beta);
        assertThat(winner.getPoints()).isEqualTo(70 + 2 + 30);
        assertThat(winner.getSharkFights()).isEqualTo(1);
    }

    @Test
    void finishedBattleCannotBeFinalizedAgain() {
        battle.setStatus(BattleStatus.FINALIZADA);

        assertThatThrownBy(() -> battleService.finalizeBattle(10))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void battleNeedsExactlyTwoStartups() {
        battle.getParticipants().remove(betaInBattle);

        assertThatThrownBy(() -> battleService.finalizeBattle(10))
                .isInstanceOf(RuntimeException.class);
    }

    private static StartupModel startup(int id, String name) {
        StartupModel startup = new StartupModel();
        startup.setId(id);
        startup.setName(name);
        startup.setSlogan("slogan");
        startup.setFoundationYear(2020);
        return startup;
    }

    private static StartupBattleModel participation(StartupModel startup, BattleModel battle) {
        StartupBattleModel participation = new StartupBattleModel();
        participation.setStartup(startup);
        participation.setBattle(battle);
        participation.setPontuacaoInicial(startup.getPoints());
        return participation;
    }
}

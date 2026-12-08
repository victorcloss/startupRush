package com.victorclossduarte.startupRush.service;

import com.victorclossduarte.startupRush.enums.BattleStatus;
import com.victorclossduarte.startupRush.enums.TournamentStatus;
import com.victorclossduarte.startupRush.model.BattleModel;
import com.victorclossduarte.startupRush.model.RoundModel;
import com.victorclossduarte.startupRush.model.StartupModel;
import com.victorclossduarte.startupRush.model.TournamentModel;
import com.victorclossduarte.startupRush.repository.BattleRepository;
import com.victorclossduarte.startupRush.repository.RoundRepository;
import com.victorclossduarte.startupRush.repository.StartupBattleRepository;
import com.victorclossduarte.startupRush.repository.StartupRepository;
import com.victorclossduarte.startupRush.repository.TournamentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TournamentServiceTest {

    @Mock
    private TournamentRepository tournamentRepository;
    @Mock
    private StartupRepository startupRepository;
    @Mock
    private RoundRepository roundRepository;
    @Mock
    private BattleRepository battleRepository;
    @Mock
    private StartupBattleRepository startupBattleRepository;

    @InjectMocks
    private TournamentService tournamentService;

    private TournamentModel tournament;

    @BeforeEach
    void setUp() {
        tournament = new TournamentModel();
        tournament.setTournamentId(1);
        tournament.setStatus(TournamentStatus.NAO_INICIADO);

        when(tournamentRepository.findById(1)).thenReturn(Optional.of(tournament));
        when(tournamentRepository.save(any(TournamentModel.class))).thenAnswer(inv -> inv.getArgument(0));
        when(roundRepository.save(any(RoundModel.class))).thenAnswer(inv -> inv.getArgument(0));
        when(battleRepository.save(any(BattleModel.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void tournamentNeedsAtLeastFourStartups() {
        addStartups(2);

        assertThatThrownBy(() -> tournamentService.startTournament(1))
                .isInstanceOf(RuntimeException.class);
        assertThat(tournament.getStatus()).isEqualTo(TournamentStatus.NAO_INICIADO);
    }

    @Test
    void numberOfStartupsMustBeAPowerOfTwo() {
        addStartups(6);

        assertThatThrownBy(() -> tournamentService.startTournament(1))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void startingWithFourStartupsCreatesTwoBattlesWithEveryoneOnce() {
        addStartups(4);

        tournamentService.startTournament(1);

        assertThat(tournament.getStatus()).isEqualTo(TournamentStatus.EM_ANDAMENTO);
        assertThat(tournament.getCurrentRound()).isEqualTo(1);

        List<RoundModel> savedRounds = captureSavedRound();
        RoundModel firstRound = savedRounds.get(savedRounds.size() - 1);
        assertThat(firstRound.getBattles()).hasSize(2);

        List<Integer> startupIds = firstRound.getBattles().stream()
                .flatMap(b -> b.getParticipants().stream())
                .map(p -> p.getStartup().getId())
                .collect(Collectors.toList());
        assertThat(startupIds).containsExactlyInAnyOrder(1, 2, 3, 4);
    }

    @Test
    void cannotAddStartupsOnceTheTournamentHasStarted() {
        tournament.setStatus(TournamentStatus.EM_ANDAMENTO);

        assertThatThrownBy(() -> tournamentService.addStartupToTournament(1, 5))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void cannotAdvanceWhileABattleIsPending() {
        tournament.setStatus(TournamentStatus.EM_ANDAMENTO);
        tournament.setCurrentRound(1);
        RoundModel round = roundWithBattles(BattleStatus.PENDENTE, null);
        when(roundRepository.findByTournamentAndNumero(eq(tournament), eq(1))).thenReturn(List.of(round));

        assertThatThrownBy(() -> tournamentService.advanceToNextRound(1))
                .isInstanceOf(RuntimeException.class);
        assertThat(tournament.getCurrentRound()).isEqualTo(1);
    }

    @Test
    void finishingTheFinalRoundCrownsTheChampion() {
        StartupModel winner = startup(7);
        tournament.setStatus(TournamentStatus.EM_ANDAMENTO);
        tournament.setCurrentRound(2);
        RoundModel finalRound = roundWithBattles(BattleStatus.FINALIZADA, winner);
        when(roundRepository.findByTournamentAndNumero(eq(tournament), eq(2))).thenReturn(List.of(finalRound));

        TournamentModel result = tournamentService.advanceToNextRound(1);

        assertThat(result.getStatus()).isEqualTo(TournamentStatus.FINALIZADO);
        assertThat(result.getChampion()).isEqualTo(winner);
    }

    private void addStartups(int count) {
        for (int id = 1; id <= count; id++) {
            tournament.getStartups().add(startup(id));
        }
    }

    private List<RoundModel> captureSavedRound() {
        var captor = org.mockito.ArgumentCaptor.forClass(RoundModel.class);
        org.mockito.Mockito.verify(roundRepository, org.mockito.Mockito.atLeastOnce()).save(captor.capture());
        return captor.getAllValues();
    }

    private RoundModel roundWithBattles(BattleStatus status, StartupModel winner) {
        RoundModel round = new RoundModel();
        round.setNumero(tournament.getCurrentRound());
        BattleModel battle = new BattleModel();
        battle.setStatus(status);
        battle.setWinner(winner);
        round.getBattles().add(battle);
        return round;
    }

    private static StartupModel startup(int id) {
        StartupModel startup = new StartupModel();
        startup.setId(id);
        startup.setName("Startup " + id);
        startup.setSlogan("slogan");
        startup.setFoundationYear(2020);
        return startup;
    }
}

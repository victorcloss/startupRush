package com.victorclossduarte.startupRush.service;

import com.victorclossduarte.startupRush.enums.BattleStatus;
import com.victorclossduarte.startupRush.model.BattleModel;
import com.victorclossduarte.startupRush.model.RoundModel;
import com.victorclossduarte.startupRush.model.StartupBattleModel;
import com.victorclossduarte.startupRush.model.StartupModel;
import com.victorclossduarte.startupRush.repository.BattleRepository;
import com.victorclossduarte.startupRush.repository.StartupBattleRepository;
import com.victorclossduarte.startupRush.repository.StartupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class BattleService {
    private static final Logger log = LoggerFactory.getLogger(BattleService.class);

    @Autowired
    private BattleRepository battleRepository;

    @Autowired
    private StartupRepository startupRepository;

    @Autowired
    private StartupBattleRepository startupBattleRepository;

    public List<BattleModel> getAllBattles() {
        return (List<BattleModel>) battleRepository.findAll();
    }

    public BattleModel getBattleById(int id) {
        return battleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Batalha não encontrada"));
    }

    public List<BattleModel> getBattlesByRound(RoundModel round) {
        return battleRepository.findByRound(round);
    }

    public StartupBattleModel getParticipation(int battleId, int startupId) {
        BattleModel battle = getBattleById(battleId);
        StartupModel startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new RuntimeException("Startup não encontrada"));

        Optional<StartupBattleModel> participation = startupBattleRepository.findByStartupAndBattle(startup, battle);
        if (!participation.isPresent()) {
            throw new RuntimeException("Startup não está participando desta batalha");
        }

        return participation.get();
    }

    @Transactional
    public BattleModel applyPitchConvincente(int battleId, int startupId) {
        BattleModel battle = getBattleById(battleId);

        if (battle.getStatus() == BattleStatus.FINALIZADA) {
            throw new RuntimeException("Não é possível aplicar eventos em uma batalha finalizada");
        }

        StartupBattleModel participation = getParticipation(battleId, startupId);
        if (participation == null) {
            throw new RuntimeException("Participação não encontrada");
        }
        if (participation.getPitchConvincente()) {
            throw new RuntimeException("Pitch convincente já foi aplicado para esta startup");
        }

        StartupModel startup = participation.getStartup();
        startup.setPoints(startup.getPoints() + 6);
        startup.setGoodPitch(startup.getGoodPitch() + 1);

        participation.setPitchConvincente(true);
        participation.setPontuacaoFinal(startup.getPoints());

        startupRepository.save(startup);
        startupBattleRepository.save(participation);

        return battleRepository.save(battle);
    }

    @Transactional
    public BattleModel applyProdutoComBugs(int battleId, int startupId) {
        BattleModel battle = getBattleById(battleId);

        if (battle.getStatus() == BattleStatus.FINALIZADA) {
            throw new RuntimeException("Não é possível aplicar eventos em uma batalha finalizada");
        }

        StartupBattleModel participation = getParticipation(battleId, startupId);

        if (participation.getProdutoComBugs()) {
            throw new RuntimeException("Produto com bugs já foi aplicado para esta startup");
        }

        StartupModel startup = participation.getStartup();
        startup.setPoints(startup.getPoints() - 4);
        startup.setBugProd(startup.getBugProd() + 1);

        participation.setProdutoComBugs(true);
        participation.setPontuacaoFinal(startup.getPoints());

        startupRepository.save(startup);
        startupBattleRepository.save(participation);

        return battleRepository.save(battle);
    }

    @Transactional
    public BattleModel applyBoaTracaoUsuarios(int battleId, int startupId) {
        BattleModel battle = getBattleById(battleId);

        if (battle.getStatus() == BattleStatus.FINALIZADA) {
            throw new RuntimeException("Não é possível aplicar eventos em uma batalha finalizada");
        }

        StartupBattleModel participation = getParticipation(battleId, startupId);

        if (participation.getBoaTracaoUsuarios()) {
            throw new RuntimeException("Boa tração de usuários já foi aplicada para esta startup");
        }

        StartupModel startup = participation.getStartup();
        startup.setPoints(startup.getPoints() + 3);
        startup.setUserTract(startup.getUserTract() + 1);

        participation.setBoaTracaoUsuarios(true);
        participation.setPontuacaoFinal(startup.getPoints());

        startupRepository.save(startup);
        startupBattleRepository.save(participation);

        return battleRepository.save(battle);
    }

    @Transactional
    public BattleModel applyInvestidorIrritado(int battleId, int startupId) {
        BattleModel battle = getBattleById(battleId);

        if (battle.getStatus() == BattleStatus.FINALIZADA) {
            throw new RuntimeException("Não é possível aplicar eventos em uma batalha finalizada");
        }

        StartupBattleModel participation = getParticipation(battleId, startupId);

        if (participation.getInvestidorIrritado()) {
            throw new RuntimeException("Investidor irritado já foi aplicado para esta startup");
        }

        StartupModel startup = participation.getStartup();
        startup.setPoints(startup.getPoints() - 6);
        startup.setIrritInv(startup.getIrritInv() + 1);

        participation.setInvestidorIrritado(true);
        participation.setPontuacaoFinal(startup.getPoints());

        startupRepository.save(startup);
        startupBattleRepository.save(participation);

        return battleRepository.save(battle);
    }

    @Transactional
    public BattleModel applyFakeNewsNoPitch(int battleId, int startupId) {
        BattleModel battle = getBattleById(battleId);

        if (battle.getStatus() == BattleStatus.FINALIZADA) {
            throw new RuntimeException("Não é possível aplicar eventos em uma batalha finalizada");
        }

        StartupBattleModel participation = getParticipation(battleId, startupId);

        if (participation.getFakeNewsNoPitch()) {
            throw new RuntimeException("Fake news no pitch já foi aplicado para esta startup");
        }

        StartupModel startup = participation.getStartup();
        startup.setPoints(startup.getPoints() - 8);
        startup.setFakeNewsP(startup.getFakeNewsP() + 1);

        participation.setFakeNewsNoPitch(true);
        participation.setPontuacaoFinal(startup.getPoints());

        startupRepository.save(startup);
        startupBattleRepository.save(participation);

        return battleRepository.save(battle);
    }

    @Transactional
    public BattleModel finalizeBattle(int battleId) {
        BattleModel battle = getBattleById(battleId);

        if (battle.getStatus() == BattleStatus.FINALIZADA) {
            throw new RuntimeException("Esta batalha já foi finalizada");
        }

        List<StartupBattleModel> participants = battle.getParticipants();
        if (participants.size() != 2) {
            throw new RuntimeException("Uma batalha deve ter exatamente 2 startups");
        }

        StartupModel startup1 = findStartup(participants.get(0).getStartup().getId());
        StartupModel startup2 = findStartup(participants.get(1).getStartup().getId());

        StartupModel winner;
        if (startup1.getPoints() != startup2.getPoints()) {
            winner = startup1.getPoints() > startup2.getPoints() ? startup1 : startup2;
            battle.setSharkFight(false);
        } else {
            battle.setSharkFight(true);
            winner = executeSharkFight(battle, startup1, startup2);
        }

        battle.setWinner(winner);
        battle.setStatus(BattleStatus.FINALIZADA);
        BattleModel savedBattle = battleRepository.saveAndFlush(battle);

        for (StartupBattleModel participant : participants) {
            participant.setPontuacaoFinal(participant.getStartup().getPoints());
            startupBattleRepository.save(participant);
        }

        winner.setPoints(winner.getPoints() + 30);
        winner.setWins(winner.getWins() + 1);
        startupRepository.save(winner);

        log.info("Battle {} finished: {} vs {}, winner {} (shark fight: {})",
                battleId, startup1.getName(), startup2.getName(), winner.getName(), battle.getSharkFight());
        return savedBattle;
    }

    private StartupModel findStartup(int id) {
        return startupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Startup não encontrada"));
    }

    private StartupModel executeSharkFight(BattleModel battle, StartupModel startup1, StartupModel startup2) {
        Random random = new Random();
        boolean isStartup1Winner = random.nextBoolean();

        StartupModel winner = isStartup1Winner ? startup1 : startup2;


        StartupBattleModel winnerParticipation = null;
        for (StartupBattleModel participation : battle.getParticipants()) {
            if (participation.getStartup().getId() == winner.getId()) {
                winnerParticipation = participation;
                break;
            }
        }

        if (winnerParticipation == null) {
            throw new RuntimeException("Erro ao encontrar participação da startup vencedora");
        }


        winner.setPoints(winner.getPoints() + 2);
        winner.setSharkFights(winner.getSharkFights() + 1);

        winnerParticipation.setGanhouSharkFight(true);
        winnerParticipation.setPontuacaoFinal(winner.getPoints());

        startupBattleRepository.save(winnerParticipation);
        startupRepository.save(winner);

        return winner;
    }
}
package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {

        List<Unit> playerUnits = playerArmy.getUnits();
        List<Unit> computerUnits = computerArmy.getUnits();

        while (true) {

            List<Unit> turnQueue = new ArrayList<>();
            addAliveUnits(turnQueue, playerUnits);
            addAliveUnits(turnQueue, computerUnits);

            if (turnQueue.isEmpty()) {
                return;
            }

            turnQueue.sort((a, b) ->
                Integer.compare(b.getBaseAttack(), a.getBaseAttack())
            );

            Set<Unit> alreadyActed = new HashSet<>();

            for (int i = 0; i < turnQueue.size(); i++) {
                Unit attacker = turnQueue.get(i);

                if (!attacker.isAlive()) {
                    continue;
                }

                Unit target = attacker.getProgram().attack();

                if (target != null && target.isAlive()) {
                    printBattleLog.printBattleLog(attacker, target);
                }

                alreadyActed.add(attacker);

                if (!hasAlive(playerUnits) || !hasAlive(computerUnits)) {

                    boolean someoneCanAct = false;
                    for (int j = i + 1; j < turnQueue.size(); j++) {
                        Unit u = turnQueue.get(j);
                        if (u.isAlive() && !alreadyActed.contains(u)) {
                            someoneCanAct = true;
                            break;
                        }
                    }

                    if (!someoneCanAct) {
                        return;
                    }
                }
            }
        }
    }

    private void addAliveUnits(List<Unit> list, List<Unit> source) {
        for (Unit u : source) {
            if (u.isAlive()) {
                list.add(u);
            }
        }
    }

    private boolean hasAlive(List<Unit> units) {
        for (Unit u : units) {
            if (u.isAlive()) {
                return true;
            }
        }
        return false;
    }
}
package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int GRID_WIDTH = 27;
    private static final int GRID_HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {

        int n = unitList.size();
        int MAX_UNITS_TOTAL = n * MAX_UNITS_PER_TYPE;

        State[][] dp = new State[n + 1][MAX_UNITS_TOTAL + 1];
        dp[0][0] = new State(0, 0, 0, new ArrayList<>());

        for (int i = 0; i < n; i++) {
            Unit unit = unitList.get(i);

            for (int j = 0; j <= MAX_UNITS_TOTAL; j++) {
                if (dp[i][j] == null) {
                    continue;
                }

                dp[i + 1][j] = better(dp[i + 1][j], dp[i][j]);

                for (int k = 1; k <= MAX_UNITS_PER_TYPE; k++) {
                    int newCount = j + k;
                    if (newCount > MAX_UNITS_TOTAL) break;

                    int newCost = dp[i][j].cost + k * unit.getCost();
                    if (newCost > maxPoints) break;

                    int newAttack = dp[i][j].attack + k * unit.getBaseAttack();
                    int newHealth = dp[i][j].health + k * unit.getHealth();

                    List<Unit> newUnits = new ArrayList<>(dp[i][j].units);
                    for (int t = 0; t < k; t++) {
                        newUnits.add(copyUnit(unit));
                    }

                    State candidate = new State(
                        newAttack,
                        newHealth,
                        newCost,
                        newUnits
                    );

                    dp[i + 1][newCount] = better(dp[i + 1][newCount], candidate);
                }
            }
        }

        State best = null;
        for (int j = 0; j <= MAX_UNITS_TOTAL; j++) {
            best = better(best, dp[n][j]);
        }

        Army army = new Army();
        army.setUnits(best.units);
        army.setPoints(best.cost);

        setUpPositions(army.getUnits());

        return army;
    }

    private void setUpPositions(List<Unit> units) {
        int startX = 0;
        int endX = 2;

        int x = startX;
        int y = 0;

        for (Unit unit : units) {
            unit.setxCoordinate(x);
            unit.setyCoordinate(y);
            unit.setName(unit.getUnitType() + " " + x + "/" + y);

            y++;
            if (y >= GRID_HEIGHT) {
                y = 0;
                x++;
                if (x > endX) {
                    x = startX;
                }
            }
        }
    }

    private State better(State a, State b) {
        if (a == null) return b;
        if (b == null) return a;

        if (b.attack != a.attack) {
            return b.attack > a.attack ? b : a;
        }
        return b.health > a.health ? b : a;
    }

    private Unit copyUnit(Unit u) {
        return new Unit(
            u.getName(),
            u.getUnitType(),
            u.getHealth(),
            u.getBaseAttack(),
            u.getCost(),
            u.getAttackType(),
            u.getAttackBonuses(),
            u.getDefenceBonuses(),
            u.getxCoordinate(),
            u.getyCoordinate()
        );
    }

    private static class State {
        int attack;
        int health;
        int cost;
        List<Unit> units;

        State(int attack, int health, int cost, List<Unit> units) {
            this.attack = attack;
            this.health = health;
            this.cost = cost;
            this.units = units;
        }
    }
}

package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow,
                                       boolean isLeftArmyTarget) {

        List<Unit> result = new ArrayList<>();

        int rows = unitsByRow.size();

        for (int row = 0; row < rows; row++) {
            List<Unit> currentRow = unitsByRow.get(row);

            for (Unit unit : currentRow) {

                int y = unit.getyCoordinate();
                boolean blocked;

                if (isLeftArmyTarget) {
                    blocked = row > 0 && hasUnitAtY(unitsByRow.get(row - 1), y);
                } else {
                    blocked = row < rows - 1 && hasUnitAtY(unitsByRow.get(row + 1), y);
                }

                if (!blocked) {
                    result.add(unit);
                }
            }
        }
        return result;
    }

    private boolean hasUnitAtY(List<Unit> row, int y) {
        for (Unit u : row) {
            if (u.getyCoordinate() == y && u.isAlive()) {
                return true;
            }
        }
        return false;
    }
}


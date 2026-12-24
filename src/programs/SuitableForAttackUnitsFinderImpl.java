package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();

        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) continue;

            Unit best = null;
            for (Unit u : row) {
                if (u == null || !u.isAlive()) continue;

                if (best == null) {
                    best = u;
                } else if (isLeftArmyTarget) {
                    // цель — левая армия (компьютер): крайний правый (max x)
                    if (u.getxCoordinate() > best.getxCoordinate()) best = u;
                } else {
                    // цель — правая армия (игрок): крайний левый (min x)
                    if (u.getxCoordinate() < best.getxCoordinate()) best = u;
                }
            }

            if (best != null) result.add(best);
        }

        return result;
    }
}
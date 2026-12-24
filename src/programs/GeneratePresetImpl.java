package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int FRONT = 27; // x: 0..26
    private static final int VERT = 21;  // y: 0..20

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> resultUnits = new ArrayList<>();
        Map<String, Integer> countByType = new HashMap<>();
        int totalPoints = 0;

        List<Unit> types = new ArrayList<>(unitList);
        types.sort((a, b) -> {
            double atkA = (double) a.getBaseAttack() / a.getCost();
            double atkB = (double) b.getBaseAttack() / b.getCost();
            int cmp = Double.compare(atkB, atkA);
            if (cmp != 0) return cmp;
            double hpA = (double) a.getHealth() / a.getCost();
            double hpB = (double) b.getHealth() / b.getCost();
            return Double.compare(hpB, hpA);
        });

        Random random = new Random();

        for (Unit type : types) {
            int count = countByType.getOrDefault(type.getUnitType(), 0);
            while (count < MAX_UNITS_PER_TYPE && totalPoints + type.getCost() <= maxPoints) {
                int[] coords = findAvailableCoordinates(resultUnits, random);
                if (coords == null) break;

                count++;
                countByType.put(type.getUnitType(), count);

                Unit newUnit = new Unit(
                        type.getUnitType() + " " + count,
                        type.getUnitType(),
                        type.getHealth(),
                        type.getBaseAttack(),
                        type.getCost(),
                        type.getAttackType(),
                        type.getAttackBonuses(),
                        type.getDefenceBonuses(),
                        coords[0],  // x — фронт (0..26)
                        coords[1]   // y — вертикаль (0..20)
                );

                resultUnits.add(newUnit);
                totalPoints += type.getCost();
            }
        }

        army.setUnits(resultUnits);
        army.setPoints(totalPoints);
        return army;
    }

    private int[] findAvailableCoordinates(List<Unit> units, Random random) {
        for (int attempt = 0; attempt < 200; attempt++) {
            int x = random.nextInt(3); // фронт 0..26
            int y = random.nextInt(VERT);  // вертикаль 0..20

            // Компьютер должен стоять в левой части поля (например, x < 3),
            // если игра рисует x по горизонтали.
            // Если хочешь строго слева — раскомментируй:
            // x = random.nextInt(3);

            boolean occupied = false;
            for (Unit u : units) {
                if (u.getxCoordinate() == x && u.getyCoordinate() == y) {
                    occupied = true;
                    break;
                }
            }
            if (!occupied) return new int[]{x, y};
        }
        return null;
    }
}
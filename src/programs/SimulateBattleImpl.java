package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerUnits = new ArrayList<>(computerArmy.getUnits());

        int round = 0;

        while (hasAlive(playerUnits) && hasAlive(computerUnits)) {
            round++;
            List<Unit> playerOrder = aliveSorted(playerUnits);
            List<Unit> computerOrder = aliveSorted(computerUnits);

            int p = 0, c = 0;

            while (p < playerOrder.size() || c < computerOrder.size()) {
                if (p < playerOrder.size()) {
                    Unit attacker = playerOrder.get(p++);
                    if (attacker.isAlive()) {
                        Unit target = attacker.getProgram().attack();
                        if (target != null) {
                            printBattleLog.printBattleLog(attacker, target);
                            System.out.println("Раунд " + round + ": "
                                    + attacker.getName() + " атакует " + target.getName()
                                    + " (здоровье цели: " + target.getHealth() + ")");
                        }
                    }
                }

                if (c < computerOrder.size()) {
                    Unit attacker = computerOrder.get(c++);
                    if (attacker.isAlive()) {
                        Unit target = attacker.getProgram().attack();
                        if (target != null) {
                            printBattleLog.printBattleLog(attacker, target);
                            System.out.println("Раунд " + round + ": "
                                    + attacker.getName() + " атакует " + target.getName()
                                    + " (здоровье цели: " + target.getHealth() + ")");
                        }
                    }
                }
            }

            long playerAlive = playerUnits.stream().filter(Unit::isAlive).count();
            long computerAlive = computerUnits.stream().filter(Unit::isAlive).count();
            System.out.println("=== Раунд " + round + " завершён: игрок=" + playerAlive
                    + ", компьютер=" + computerAlive + " ===");
        }

        System.out.println("=== Бой завершён ===");
    }

    private boolean hasAlive(List<Unit> units) {
        for (Unit u : units) {
            if (u.isAlive()) return true;
        }
        return false;
    }

    private List<Unit> aliveSorted(List<Unit> units) {
        List<Unit> alive = new ArrayList<>();
        for (Unit u : units) {
            if (u.isAlive()) alive.add(u);
        }
        alive.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return alive;
    }
}
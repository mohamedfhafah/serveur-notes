package fr.univ_amu.fr.formation.m1info.gla.model.formulas;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.*;

class ToStringFormulaVisitorTest {
    @Test
    void testToStringVisitorVariable() {
        Formula variableFormula = new VariableFormula("ET");
        ToStringFormulaVisitor toStringVisitor = new ToStringFormulaVisitor();
        assertThat(variableFormula.accept(toStringVisitor)).isEqualTo("ET");
    }


}

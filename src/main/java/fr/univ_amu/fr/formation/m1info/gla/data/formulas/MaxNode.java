package fr.univ_amu.fr.formation.m1info.gla.data.formulas;

import java.util.ArrayList;
import java.util.List;

public record MaxNode(List<FormulaNode> children) implements FormulaNode{
    public MaxNode(List<FormulaNode> children) {
        this.children = new ArrayList<>(children);
    }

    @Override
    public List<FormulaNode> children() {
        return new ArrayList<>(children);
    }

    @Override
    public <R> R accept(FormulaNodeVisitor<R> visitor) {
        return visitor.visitMaxNode(this);
    }
}
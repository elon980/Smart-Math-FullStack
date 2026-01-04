package com.example.SmartMathProjectBackend.utils;

import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;


public class LinearEquation extends ExpressionNode{
    private int a;
    private int b;
    private int c;


    private LinearEquation() {
        super();
        setIsLeaf(false);
        setOperator('=');
    }


    public LinearEquation(Difficulty depth) {
        this();

        switch (depth) {
            case EASY:
                generateSimpleEquation();
                break;
            case MEDIUM:
                generateMediumEquation();
                break;
            case HARD:
                generateHardEquation();
                break;
            default:
                throw new IllegalArgumentException("Depth must be 0, 1 or 2");
        }
    }

    private void generateSimpleEquation() {
        this.a = randomNumByLimit(Difficulty.EASY, Topic.EQ);
        this.b = randomNumByLimit(Difficulty.EASY, Topic.EQ);
        int x = randomNumByLimit(Difficulty.EASY, Topic.EQ);
        this.c = a * x + b;

        ExpressionNode leftNode = new ExpressionNode('+',
                new ExpressionNode('*', new ExpressionNode(this.a), createVariableNode()),
                new ExpressionNode(this.b));
        ExpressionNode rightNode = new ExpressionNode(this.c);

        setLeft(leftNode);
        setRight(rightNode);
    }

    private void generateMediumEquation() {
        this.a = randomNumByLimit(Difficulty.MEDIUM, Topic.EQ);
        int d = randomNumByLimit(Difficulty.MEDIUM, Topic.EQ);
        this.b = randomNumByLimit(Difficulty.MEDIUM, Topic.EQ);
        int x = randomNumByLimit(Difficulty.MEDIUM, Topic.EQ);
        this.c = (a + d) * x + b;

        ExpressionNode leftNode = new ExpressionNode('+',
                new ExpressionNode('+',
                        new ExpressionNode('*', new ExpressionNode(a), createVariableNode()),
                        new ExpressionNode('*', new ExpressionNode(d), createVariableNode())),
                new ExpressionNode(b));

        setLeft(leftNode);
        setRight(new ExpressionNode(c));
    }

    private void generateHardEquation() {
        this.a = randomNumByLimit(Difficulty.HARD, Topic.EQ);
        int d;
        do {
            d = randomNumByLimit(Difficulty.HARD, Topic.EQ);
        } while (a == d);

        this.b = randomNumByLimit(Difficulty.HARD, Topic.EQ);
        int x = randomNumByLimit(Difficulty.HARD, Topic.EQ);
        this.c = (a * x) + b - (d * x);

        ExpressionNode leftNode = new ExpressionNode('+',
                new ExpressionNode('*', new ExpressionNode(a), createVariableNode()),
                new ExpressionNode(b));

        ExpressionNode rightNode = new ExpressionNode('+',
                new ExpressionNode('*', new ExpressionNode(d), createVariableNode()),
                new ExpressionNode(c));

        setLeft(leftNode);
        setRight(rightNode);
    }

    @Override
    public String treeToString() {
        String leftStr = (getLeft() != null) ? getLeft().treeToString() : "null";
        String rightStr = (getRight() != null) ? getRight().treeToString() : "null";
        return leftStr + " = " + rightStr;
    }

    public int solveForX() {
        if (getOperator() != '=') {
            throw new IllegalStateException("Not an equation");
        }

        try {

            if (getLeft().getOperator() == '+' &&
                    getLeft().getLeft().getOperator() == '*' &&
                    getRight().getIsLeaf()) {
                return (c - b) / a;
            }

            else if (getLeft().getOperator() == '+' &&
                    getLeft().getLeft().getOperator() == '+') {
                int d = getLeft().getLeft().getRight().getLeft().getValue();
                return (c - b) / (a + d);
            }

            else {
                int d = getRight().getLeft().getLeft().getValue();
                if (a == d) return -1;
                return (c - b) / (a - d);
            }
        } catch (Exception e) {
            return -1;
        }
    }

    private ExpressionNode createVariableNode() {
        ExpressionNode node = new ExpressionNode();
        node.setIsLeaf(true);
        node.setValue(null);
        return node;
    }
}

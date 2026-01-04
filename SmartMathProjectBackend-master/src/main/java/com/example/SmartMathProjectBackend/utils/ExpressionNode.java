package com.example.SmartMathProjectBackend.utils;

import com.example.SmartMathProjectBackend.enums.Difficulty;
import com.example.SmartMathProjectBackend.enums.Topic;
import lombok.Getter;
import lombok.Setter;

import java.util.Random;
import java.util.Stack;

import static com.example.SmartMathProjectBackend.utils.Constants.*;

@Getter
@Setter
public class ExpressionNode {

    private static final Random RANDOM = new Random();

    private static final char[][] OPERATORS = {
            ADD_SUB_OPERATORS,
            MULT_DEV_OPERATORS,
            EQ_OPERATORS
    };

    private static final int[][] LIMIT = {
            ADD_SUB_LIMIT,
            MULT_DEV_LIMIT,
            EQ_LIMIT};


    private Boolean isLeaf;
    private Integer value;
    private Character operator;
    private ExpressionNode left, right;

    public ExpressionNode(Difficulty difficulty, Topic topic) {
        ExpressionNode generatedNode = generateExpression(difficulty, topic);
        this.isLeaf = generatedNode.isLeaf;
        this.value = generatedNode.value;
        this.operator = generatedNode.operator;
        this.left = generatedNode.left;
        this.right = generatedNode.right;
    }

    public ExpressionNode(String exp) {
        ExpressionNode expressionNode = parseExpression(exp);
        this.isLeaf = expressionNode.isLeaf;
        this.value = expressionNode.value;
        this.operator = expressionNode.operator;
        this.left = expressionNode.left;
        this.right = expressionNode.right;
    }

    protected ExpressionNode() {
        this.isLeaf = null;
        this.value = null;
        this.operator = null;
        this.left = null;
        this.right = null;
    }

    protected ExpressionNode(int value) {
        this.isLeaf = true;
        this.value = value;
    }

    protected  ExpressionNode(char operator, ExpressionNode left, ExpressionNode right) {
        this.isLeaf = false;
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    public ExpressionNode parseExpression(String expr) {
        Stack<ExpressionNode> nodes = new Stack<>();
        Stack<Character> operators = new Stack<>();
        expr = expr.replaceAll("\\s+", "");

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isDigit(c)) {
                int num = 0;
                while (i < expr.length() && Character.isDigit(expr.charAt(i))) {
                    num = num * 10 + (expr.charAt(i) - '0');
                    i++;
                }
                i--;
                nodes.push(new ExpressionNode(num));
            } else if (c == '(') {
                operators.push(c);
            } else if (c == ')') {
                while (!operators.isEmpty() && operators.peek() != '(') {
                    nodes.push(applyOperator(operators.pop(), nodes.pop(), nodes.pop()));
                }
                operators.pop();
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                while (!operators.isEmpty() && precedence(operators.peek()) >= precedence(c)) {
                    nodes.push(applyOperator(operators.pop(), nodes.pop(), nodes.pop()));
                }
                operators.push(c);
            }
        }

        while (!operators.isEmpty()) {
            nodes.push(applyOperator(operators.pop(), nodes.pop(), nodes.pop()));
        }

        return nodes.pop();
    }

    private static ExpressionNode applyOperator(char op, ExpressionNode right, ExpressionNode left) {
        return new ExpressionNode(op, left, right);
    }

    private static int precedence(char op) {
        return switch (op) {
            case '+', '-' -> 1;
            case '*', '/' -> 2;
            default -> -1;
        };
    }


    public int evaluate() {
        if (isLeaf) {
            if (value == null) {
                throw new UnsupportedOperationException("Cannot evaluate a variable node");
            }
            return value;
        }

        int leftVal = left.evaluate();
        int rightVal = right.evaluate();

        return switch (operator) {
            case '+' -> leftVal + rightVal;
            case '-' -> leftVal - rightVal;
            case '*' -> leftVal * rightVal;
            case '/' -> rightVal != 0 ? leftVal / rightVal : 0;
            default -> throw new IllegalArgumentException("Unknown operator: " + operator);
        };
    }


    public String treeToString() {
        if (isLeaf) {
            return value == null ? "x" : value.toString();
        }

        String leftStr = (left != null) ? left.treeToString() : "null";
        String rightStr = (right != null) ? right.treeToString() : "null";

        return "(" + leftStr + " " + operator + " " + rightStr + ")";
    }


    protected ExpressionNode generateExpression(Difficulty difficulty, Topic topic) {

        ExpressionNode expressionNode = new ExpressionNode();
        if (topic == Topic.ADD_SUB) {
            expressionNode =  generateAddSubExpression(difficulty, topic);
        } else if (topic == Topic.MULT_DEV) {
            expressionNode = generateMultDevExpression(difficulty, topic);
        }
        return expressionNode;
    }

    private ExpressionNode generateMultDevExpression(Difficulty difficulty, Topic topic) {
        char operator = randomOperator(topic);

        if (difficulty == Difficulty.EASY) {
            if (operator == '*') {
                return createSimpleMultNode(difficulty, topic);
            } else {
                return createSimpleDivisionNode(difficulty, topic);
            }
        }
        else if (difficulty == Difficulty.MEDIUM) {
            if (operator == '*') {
                return new ExpressionNode('*',
                        createSimpleMultNode(Difficulty.EASY, topic),
                        createSimpleMultNode(Difficulty.EASY, topic));
            } else {
                return createNestedDivisionNode(Difficulty.EASY, topic);
            }
        }
        else {
            if (operator == '*') {
                return new ExpressionNode('*',
                        generateMultDevExpression(Difficulty.MEDIUM, topic),
                        generateMultDevExpression(Difficulty.MEDIUM, topic));
            } else {
                return createSafeDivisionCombo(Difficulty.MEDIUM, topic);
            }
        }
    }

    private ExpressionNode createSimpleDivisionNode(Difficulty difficulty, Topic topic) {
        ExpressionNode[] pair = createDivisiblePair(difficulty, topic);
        return new ExpressionNode('/', pair[0], pair[1]);
    }

    private ExpressionNode createNestedDivisionNode(Difficulty difficulty, Topic topic) {
        ExpressionNode[] pair1 = createDivisiblePair(difficulty, topic);
        ExpressionNode[] pair2 = createDivisiblePair(difficulty, topic);

        int result1 = pair1[0].evaluate() / pair1[1].evaluate();
        int result2 = pair2[0].evaluate() / pair2[1].evaluate();

        if ((result1 * result2) != (result1 * pair2[0].evaluate() / pair2[1].evaluate())) {
            pair2 = adjustForIntegerDivision(result1, difficulty, topic);
        }

        return new ExpressionNode('*',
                new ExpressionNode('/', pair1[0], pair1[1]),
                new ExpressionNode('/', pair2[0], pair2[1]));
    }

    private ExpressionNode createSafeDivisionCombo(Difficulty difficulty, Topic topic) {
        ExpressionNode left = createNestedDivisionNode(difficulty, topic);
        ExpressionNode right = createNestedDivisionNode(difficulty, topic);
        char safeOperator = RANDOM.nextBoolean() ? '+' : '-';
        return createExpressionWithValidSubtraction(safeOperator, left, right);
    }

    private ExpressionNode[] adjustForIntegerDivision(int referenceResult, Difficulty difficulty, Topic topic) {
        int divisor = randomNumByLimit(difficulty, topic);
        if (divisor == 0) divisor = 1;
        int dividend = referenceResult * divisor;
        return new ExpressionNode[]{new ExpressionNode(dividend), new ExpressionNode(divisor)};
    }

    private ExpressionNode createSimpleMultNode(Difficulty difficulty, Topic topic) {
        return new ExpressionNode('*',
                new ExpressionNode(randomNumByLimit(difficulty, topic)),
                new ExpressionNode(randomNumByLimit(difficulty, topic)));
    }


    private ExpressionNode[] createDivisiblePair(Difficulty difficulty, Topic topic) {
        int rightValue = randomNumByLimit(difficulty, topic);
        if (rightValue == 0) rightValue = 1;
        int multiplier = randomNumByLimit(difficulty, topic);
        int leftValue = rightValue * multiplier;
        return new ExpressionNode[]{new ExpressionNode(leftValue), new ExpressionNode(rightValue)};
    }

    private char randomOperator(Topic topic) {
        return OPERATORS[topic.ordinal()][RANDOM.nextInt(OPERATORS[topic.ordinal()].length)];
    }

    protected int randomNumByLimit(Difficulty difficulty, Topic topic) {
        return RANDOM.nextInt(LIMIT[topic.ordinal()][difficulty.ordinal()]) + 1;
    }

    private ExpressionNode generateAddSubExpression(Difficulty difficulty, Topic topic) {
        Stack<ExpressionNode> stack = new Stack<>();

        int numLeaves = (int) Math.pow(2, difficulty.ordinal());
        for (int i = 0; i < numLeaves; i++) {
            stack.push(createValidExpressionNode(difficulty, topic));
        }

        while (stack.size() > 1) {
            ExpressionNode left = stack.pop();
            ExpressionNode right = stack.pop();
            stack.push(createValidExpressionNode(left, right, topic));
        }

        return stack.pop();
    }


    private ExpressionNode createValidExpressionNode(Difficulty difficulty, Topic topic) {
        ExpressionNode left = new ExpressionNode(randomNumByLimit(difficulty, topic));
        ExpressionNode right = new ExpressionNode(randomNumByLimit(difficulty, topic));
        char operator = randomOperator(topic);
        return createExpressionWithValidSubtraction(operator, left, right);
    }

    private ExpressionNode createValidExpressionNode(ExpressionNode left, ExpressionNode right, Topic topic) {
        char operator = randomOperator(topic);
        return createExpressionWithValidSubtraction(operator, left, right);
    }

    private ExpressionNode createExpressionWithValidSubtraction(char operator, ExpressionNode left, ExpressionNode right) {
        if (operator == '-' && left.evaluate() < right.evaluate()) {
            return new ExpressionNode(operator, right, left);
        }
        return new ExpressionNode(operator, left, right);
    }

}

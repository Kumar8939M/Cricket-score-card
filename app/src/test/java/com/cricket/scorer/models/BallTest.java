package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Ball model.
 */
public class BallTest {

    @Test
    public void constructor_default_createsEmptyBall() {
        Ball ball = new Ball();
        assertEquals(0, ball.id);
        assertEquals(0, ball.runs);
        assertFalse(ball.isWicket);
    }

    @Test
    public void constructor_parameterized_setsFieldsCorrectly() {
        Ball ball = new Ball(1, 5, 3, 4, 10, 20);
        assertEquals(1, ball.inningId);
        assertEquals(5, ball.matchId);
        assertEquals(3, ball.overNumber);
        assertEquals(4, ball.ballNumber);
        assertEquals(10, ball.batsmanId);
        assertEquals(20, ball.bowlerId);
        assertEquals(0, ball.runs);
        assertFalse(ball.isWicket);
    }

    @Test
    public void ball_normalDelivery_setsCorrectly() {
        Ball ball = new Ball(1, 1, 1, 1, 1, 1);
        ball.runs = 4;
        ball.ballType = "Normal";
        ball.batsmanName = "Virat Kohli";
        ball.bowlerName = "Mitchell Starc";

        assertEquals(4, ball.runs);
        assertEquals("Normal", ball.ballType);
        assertEquals("Virat Kohli", ball.batsmanName);
        assertEquals("Mitchell Starc", ball.bowlerName);
    }

    @Test
    public void ball_wicketDelivery_setsCorrectly() {
        Ball ball = new Ball(1, 1, 5, 3, 1, 1);
        ball.runs = 0;
        ball.ballType = "Normal";
        ball.isWicket = true;
        ball.wicketType = "Bowled";

        assertEquals(0, ball.runs);
        assertTrue(ball.isWicket);
        assertEquals("Bowled", ball.wicketType);
    }

    @Test
    public void ball_wideBall_setsCorrectly() {
        Ball ball = new Ball(1, 1, 2, 0, 1, 1);
        ball.runs = 1;
        ball.ballType = "Wide";
        ball.isWicket = false;

        assertEquals(1, ball.runs);
        assertEquals("Wide", ball.ballType);
        assertFalse(ball.isWicket);
    }

    @Test
    public void ball_noBall_setsCorrectly() {
        Ball ball = new Ball(1, 1, 2, 0, 1, 1);
        ball.runs = 1;
        ball.ballType = "No Ball";
        ball.isWicket = false;

        assertEquals(1, ball.runs);
        assertEquals("No Ball", ball.ballType);
    }

    @Test
    public void ball_byeAndLegBye_setsCorrectly() {
        Ball ball1 = new Ball(1, 1, 1, 1, 1, 1);
        ball1.runs = 1;
        ball1.ballType = "Bye";
        assertEquals("Bye", ball1.ballType);

        Ball ball2 = new Ball(1, 1, 1, 2, 1, 1);
        ball2.runs = 1;
        ball2.ballType = "Leg Bye";
        assertEquals("Leg Bye", ball2.ballType);
    }
}


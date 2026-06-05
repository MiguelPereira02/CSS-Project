package pt.ul.fc.css.JavaFX.Java.Models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Review {
    private final IntegerProperty score = new SimpleIntegerProperty();
    private final StringProperty comment = new SimpleStringProperty();
    private final StringProperty reviewerName = new SimpleStringProperty();

    public Review(int score, String comment, String reviewerName) {
        setScore(score);
        setComment(comment);
        setReviewerName(reviewerName);
    }

    public int getScore() {
        return score.get();
    }

    public void setScore(int score) {
        this.score.set(score);
    }

    public IntegerProperty scoreProperty() {
        return score;
    }

    public String getComment() {
        return comment.get();
    }

    public void setComment(String comment) {
        this.comment.set(comment);
    }

    public StringProperty commentProperty() {
        return comment;
    }

    public String getReviewerName() {
        return reviewerName.get();
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName.set(reviewerName);
    }

    public StringProperty reviewerNameProperty() {
        return reviewerName;
    }

    @Override
    public String toString() {
        return "Review by " + getReviewerName() + " (" + getScore() + "/10)";
    }

}

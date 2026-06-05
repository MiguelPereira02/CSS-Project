package pt.ul.fc.css.tascaeats.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.Dtos.Review.ReviewCreateDTO;
import pt.ul.fc.css.tascaeats.Dtos.Review.ReviewResponseDTO;
import pt.ul.fc.css.tascaeats.Services.ReviewService;

@RestController
@RequestMapping("/css/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * Cria uma nova avaliação.
     * 
     * @param dto Dados necessários para a criação da avaliação.
     * @return Resposta contendo o DTO da avaliação criada.
     */
    @PostMapping
    public ResponseEntity<ReviewResponseDTO> createReview(@RequestBody ReviewCreateDTO dto) {
        ReviewResponseDTO result = reviewService.createReview(dto);
        return ResponseEntity.ok(result);
    }
}

package com.example.chess

data class ChessPuzzle(
    val id: String,
    val titleEn: String,
    val titleVi: String,
    val themeEn: String,
    val themeVi: String,
    val rating: Int,
    val fen: String,
    val solutionUci: List<String>,
    val hintEn: String,
    val hintVi: String
)

data class LessonStep(
    val fen: String,
    val expectedMoveUci: String,
    val instructionEn: String,
    val instructionVi: String,
    val feedbackEn: String,
    val feedbackVi: String
)

data class ChessLesson(
    val id: String,
    val titleEn: String,
    val titleVi: String,
    val categoryEn: String,
    val categoryVi: String,
    val durationMin: Int,
    val level: Int,
    val steps: List<LessonStep>
)

object ChessContent {

    val puzzles: List<ChessPuzzle> = listOf(
        ChessPuzzle(
            id = "daily_1",
            titleEn = "Daily Puzzle",
            titleVi = "Câu đố hằng ngày",
            themeEn = "Mate in 1",
            themeVi = "Chiếu hết 1 nước",
            rating = 820,
            fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            solutionUci = listOf("a1a8"),
            hintEn = "Look at Black's vulnerable back rank.",
            hintVi = "Hãy chú ý hàng ngang cuối yếu của Đen."
        ),
        ChessPuzzle(
            id = "daily_2",
            titleEn = "Scholar's Finish",
            titleVi = "Đòn kết thúc nhanh",
            themeEn = "Mate in 1",
            themeVi = "Chiếu hết 1 nước",
            rating = 760,
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionUci = listOf("h5f7"),
            hintEn = "The f7 pawn is only defended by the king.",
            hintVi = "Tốt f7 chỉ được mỗi vua bảo vệ."
        ),
        ChessPuzzle(
            id = "daily_3",
            titleEn = "Royal Knight Fork",
            titleVi = "Chĩa đôi bằng mã",
            themeEn = "Fork",
            themeVi = "Đòn chĩa đôi",
            rating = 1040,
            fen = "r3k3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w - - 0 1",
            solutionUci = listOf("d5c7"),
            hintEn = "Check the king and attack the rook at the same time.",
            hintVi = "Chiếu vua và tấn công xe cùng lúc."
        ),
        ChessPuzzle(
            id = "daily_4",
            titleEn = "Smothered Strike",
            titleVi = "Chiếu nghẹt",
            themeEn = "Mate in 1",
            themeVi = "Chiếu hết 1 nước",
            rating = 1190,
            fen = "6rk/6pp/8/6N1/8/8/6PP/6K1 w - - 0 1",
            solutionUci = listOf("g5f7"),
            hintEn = "Black's king is trapped behind its own pieces.",
            hintVi = "Vua Đen bị kẹt sau chính quân của nó."
        ),
        ChessPuzzle(
            id = "daily_5",
            titleEn = "Fool's Mate Strike",
            titleVi = "Chiếu hết chớp nhoáng",
            themeEn = "Mate in 1",
            themeVi = "Chiếu hết 1 nước",
            rating = 910,
            fen = "rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2",
            solutionUci = listOf("d8h4"),
            hintEn = "Check the open e1-h4 diagonal straight to White's king!",
            hintVi = "Tận dụng đường chéo mở e1-h4 thẳng vào vua Trắng!"
        ),
        ChessPuzzle(
            id = "daily_6",
            titleEn = "Corridor Mate",
            titleVi = "Chiếu hết hành lang",
            themeEn = "Back Rank",
            themeVi = "Hàng ngang cuối",
            rating = 980,
            fen = "6k1/5ppp/8/8/8/2Q5/5PPP/6K1 w - - 0 1",
            solutionUci = listOf("c3c8"),
            hintEn = "Black's pawns trap the king on the back rank.",
            hintVi = "Hàng tốt Đen đang tự nhốt vua ở hàng ngang cuối."
        ),
        ChessPuzzle(
            id = "daily_7",
            titleEn = "Rook File Strike",
            titleVi = "Xe đột kích hàng cuối",
            themeEn = "Back Rank",
            themeVi = "Hàng ngang cuối",
            rating = 1080,
            fen = "6k1/5ppp/8/8/8/5Q2/5PPP/4R1K1 w - - 0 1",
            solutionUci = listOf("e1e8"),
            hintEn = "Deliver a back-rank checkmate with your rook.",
            hintVi = "Dùng xe chiếu hết ở hàng ngang cuối."
        ),
        ChessPuzzle(
            id = "daily_8",
            titleEn = "Arabian Checkmate",
            titleVi = "Chiếu hết Ả Rập",
            themeEn = "Mate in 1",
            themeVi = "Chiếu hết 1 nước",
            rating = 1280,
            fen = "7k/R7/5N2/8/8/8/8/6K1 w - - 0 1",
            solutionUci = listOf("a7h7"),
            hintEn = "Knight covers g8 while the rook mates on h7.",
            hintVi = "Mã kiểm soát g8 trong khi xe chiếu hết tại h7."
        ),
        ChessPuzzle(
            id = "daily_9",
            titleEn = "Pawn Promotion",
            titleVi = "Phong cấp chiến thắng",
            themeEn = "Endgame",
            themeVi = "Cờ tàn",
            rating = 880,
            fen = "8/4P3/4K3/8/8/8/8/6k1 w - - 0 1",
            solutionUci = listOf("e7e8q"),
            hintEn = "Promote your pawn to a Queen!",
            hintVi = "Phong tốt thành Hậu để kết thúc ván đấu!"
        ),
        ChessPuzzle(
            id = "daily_10",
            titleEn = "Double Rook Slam",
            titleVi = "Song xe chiếu hết",
            themeEn = "Mate in 1",
            themeVi = "Chiếu hết 1 nước",
            rating = 720,
            fen = "6k1/R7/1R6/8/8/8/8/6K1 w - - 0 1",
            solutionUci = listOf("b6b8"),
            hintEn = "The rook on a7 cuts off the 7th rank.",
            hintVi = "Xe a7 đã cắt đứt hàng ngang số 7."
        )
    )

    val lessons: List<ChessLesson> = listOf(
        ChessLesson(
            id = "lesson_center",
            titleEn = "Control the Center",
            titleVi = "Kiểm soát trung tâm",
            categoryEn = "Openings",
            categoryVi = "Khai cuộc",
            durationMin = 3,
            level = 1,
            steps = listOf(
                LessonStep(
                    fen = ChessEngine.START_FEN,
                    expectedMoveUci = "e2e4",
                    instructionEn = "Push your king's pawn two squares to claim the center (e4).",
                    instructionVi = "Đẩy tốt vua 2 ô để chiếm trung tâm (e4).",
                    feedbackEn = "Brilliant start! e4 opens lines for both your queen and bishop.",
                    feedbackVi = "Khởi đầu tuyệt vời! e4 mở đường cho cả hậu và tượng."
                ),
                LessonStep(
                    fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
                    expectedMoveUci = "g1f3",
                    instructionEn = "Develop your knight toward the center and attack Black's e5 pawn.",
                    instructionVi = "Phát triển mã về trung tâm và tấn công tốt e5 của Đen.",
                    feedbackEn = "Great! Developing with tempo forces Black to defend.",
                    feedbackVi = "Rất tốt! Phát triển kèm tấn công ép Đen phải phòng thủ."
                ),
                LessonStep(
                    fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
                    expectedMoveUci = "f1c4",
                    instructionEn = "Aim your bishop at Black's weakest square: f7.",
                    instructionVi = "Chĩa tượng vào ô yếu nhất của Đen: f7.",
                    feedbackEn = "Lesson complete! You're ready to castle safely next.",
                    feedbackVi = "Hoàn thành bài học! Bạn đã sẵn sàng nhập thành an toàn."
                )
            )
        ),
        ChessLesson(
            id = "lesson_castle",
            titleEn = "King Safety & Castling",
            titleVi = "An toàn vua & Nhập thành",
            categoryEn = "Fundamentals",
            categoryVi = "Cơ bản",
            durationMin = 2,
            level = 1,
            steps = listOf(
                LessonStep(
                    fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
                    expectedMoveUci = "e1g1",
                    instructionEn = "Tuck your king safely behind pawns by castling kingside.",
                    instructionVi = "Đưa vua vào vị trí an toàn bằng cách nhập thành gần.",
                    feedbackEn = "Safe king, active rook! Castling early wins games.",
                    feedbackVi = "Vua an toàn, xe tích cực! Nhập thành sớm giúp tăng tỷ lệ thắng."
                )
            )
        ),
        ChessLesson(
            id = "lesson_fork",
            titleEn = "The Royal Fork",
            titleVi = "Đòn chĩa đôi hoàng gia",
            categoryEn = "Tactics",
            categoryVi = "Chiến thuật",
            durationMin = 4,
            level = 2,
            steps = listOf(
                LessonStep(
                    fen = "r3k3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w - - 0 1",
                    expectedMoveUci = "d5c7",
                    instructionEn = "Spot the knight square that attacks both the king and rook.",
                    instructionVi = "Tìm ô mã có thể chiếu vua và bắt xe cùng lúc.",
                    feedbackEn = "Boom! A classic fork winning a full rook.",
                    feedbackVi = "Tuyệt vời! Một đòn chĩa đôi kinh điển ăn trọn xe."
                )
            )
        ),
        ChessLesson(
            id = "lesson_backrank",
            titleEn = "Back-Rank Mate",
            titleVi = "Chiếu hết hàng cuối",
            categoryEn = "Checkmates",
            categoryVi = "Chiếu hết",
            durationMin = 3,
            level = 2,
            steps = listOf(
                LessonStep(
                    fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
                    expectedMoveUci = "a1a8",
                    instructionEn = "Black's pawns trap their own king. Deliver checkmate!",
                    instructionVi = "Tốt Đen tự nhốt vua của mình. Hãy chiếu hết!",
                    feedbackEn = "Checkmate! Always remember to make luft (escape square) for your king.",
                    feedbackVi = "Chiếu hết! Luôn nhớ mở ô thoát cho vua của bạn."
                )
            )
        ),
        ChessLesson(
            id = "lesson_promotion",
            titleEn = "Winning Endgames",
            titleVi = "Chiến thắng cờ tàn",
            categoryEn = "Endgame",
            categoryVi = "Cờ tàn",
            durationMin = 3,
            level = 3,
            steps = listOf(
                LessonStep(
                    fen = "8/4P3/4K3/8/8/8/8/6k1 w - - 0 1",
                    expectedMoveUci = "e7e8q",
                    instructionEn = "Push your passed pawn to the 8th rank to promote to a Queen.",
                    instructionVi = "Đẩy tốt thông xuống hàng 8 để phong thành Hậu.",
                    feedbackEn = "Promoted! Now you have a decisive material edge.",
                    feedbackVi = "Đã phong cấp! Bạn đã nắm lợi thế vật chất tuyệt đối."
                )
            )
        )
    )

    val sampleReviewMoves: List<String> = listOf(
        "e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5", "c3", "Nf6", "d4", "exd4", "cxd4", "Bb4+", "Nc3", "Nxe4", "O-O", "Bxc3"
    )
}

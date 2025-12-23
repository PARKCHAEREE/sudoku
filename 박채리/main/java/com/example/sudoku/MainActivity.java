package com.example.sudoku;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.widget.ToggleButton;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private BoardGenerator boardGenerator;
    private CustomButton[][] buttons = new CustomButton[9][9];
    private Random random = new Random(); // Random 객체 생성
    private TableLayout numberPad;
    private CustomButton clickedButton;
    private boolean isGameOver = false;
    private boolean hasConflict = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // BoardGenerator로 완성된 9x9 스도쿠 숫자 배열 생성
        boardGenerator = new BoardGenerator();
        int[][] board = boardGenerator.get();

        // XML의 메인 TableLayout을 찾아옴
        TableLayout tableLayout = findViewById(R.id.sudoku_board_container);
        numberPad = findViewById(R.id.number_pad);
        //보드 생성 및 초기화 함수 호출
        createBoard(tableLayout, board);
        setNumberPadListeners();

    }


    //메인 TableLayout에 3x3 블록과 셀을 동적으로 생성하고 숫자를 채우는 메서드

    private void createBoard(TableLayout tableLayout, int[][] board) {

        float density = getResources().getDisplayMetrics().density;
        int thickMargin = (int) (5 * density); // 구역 사이 굵은 선
        int thinMargin = (int) (3 * density);  // 셀 사이 얇은 선

        // 3x3 메인 블록(Block) 생성 반복문 (0~2)
        for (int i_block = 0; i_block < 3; i_block++) {
            TableRow mainRow = new TableRow(this);
            TableLayout.LayoutParams mainRowParams = new TableLayout.LayoutParams(
                    TableLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
            mainRow.setLayoutParams(mainRowParams);

            for (int j_block = 0; j_block < 3; j_block++) {
                // 3x3 셀을 담을 서브 레이아웃 생성
                TableLayout subTable = new TableLayout(this);
                TableRow.LayoutParams subTableParams = new TableRow.LayoutParams(
                        0, TableRow.LayoutParams.MATCH_PARENT, 1.0f);

                //  블록 사이에 굵은 마진 적용
                subTableParams.setMargins(thickMargin, thickMargin, thickMargin, thickMargin);
                subTable.setLayoutParams(subTableParams);
                subTable.setBackgroundColor(Color.GRAY); // 선 색상

                // 내부 1x1 셀(Cell) 생성 반복문 (0~2)
                for (int i_cell = 0; i_cell < 3; i_cell++) {
                    TableRow subRow = new TableRow(this);
                    TableLayout.LayoutParams subRowParams = new TableLayout.LayoutParams(
                            TableLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
                    subRow.setLayoutParams(subRowParams);

                    for (int j_cell = 0; j_cell < 3; j_cell++) {
                        // 9x9 전체 좌표(row, col)
                        int row = i_block * 3 + i_cell;
                        int col = j_block * 3 + j_cell;

                        // CustomButton 생성
                        buttons[row][col] = new CustomButton(this, row, col);

                        TableRow.LayoutParams buttonParams = new TableRow.LayoutParams(
                                0, TableRow.LayoutParams.MATCH_PARENT, 1.0f);

                        // 셀 사이에 얇은 마진 적용
                        buttonParams.setMargins(thinMargin, thinMargin, thinMargin, thinMargin);
                        buttons[row][col].setLayoutParams(buttonParams);


                        // 숫자 채우기
                        int number = board[row][col];
                        if (random.nextFloat() < 0.7f) {
                            buttons[row][col].set(number);
                            buttons[row][col].setClickable(false); // 고정 숫자는 클릭 금지
                            buttons[row][col].getTextView().setTextColor(Color.BLACK); // 고정 숫자: 검정
                        } else {
                            buttons[row][col].set(0); // 빈 칸
                            buttons[row][col].setClickable(true); // 빈 칸: 클릭 가능
                            buttons[row][col].getTextView().setTextColor(Color.GRAY);  // 입력 숫자: 회색

                            buttons[row][col].setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    // 게임이 종료되었으면 클릭 무시
                                    if (isGameOver) return;

                                    clickedButton = (CustomButton) view; // 현재 클릭한 버튼 저장
                                    numberPad.bringToFront();            // 숫자 패드를 맨 앞으로 가져오기
                                    numberPad.setVisibility(View.VISIBLE); // 숫자 패드 보이기
                                }
                            });
                            //  롱클릭 리스너 (메모 다이얼로그 띄우기)
                            final int finalRow = row; // 리스너 안에서 쓰기 위해 final 변수 저장
                            final int finalCol = col;

                            buttons[row][col].setOnLongClickListener(new View.OnLongClickListener() {
                                @Override
                                public boolean onLongClick(View view) {
                                    if (isGameOver) return true; // 게임 끝나면 작동 안 함

                                    // 현재 롱클릭한 버튼 가져오기
                                    final CustomButton targetBtn = buttons[finalRow][finalCol];

                                    // 다이얼로그 생성
                                    AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                                    LayoutInflater inflater = getLayoutInflater();
                                    View dialogView = inflater.inflate(R.layout.dialog_memo, null);
                                    builder.setView(dialogView);

                                    final AlertDialog dialog = builder.create();

                                    // 다이얼로그 안의 토글 버튼들 찾기
                                    final ToggleButton[] toggles = new ToggleButton[9];
                                    int[] toggleIds = {
                                            R.id.toggle1, R.id.toggle2, R.id.toggle3,
                                            R.id.toggle4, R.id.toggle5, R.id.toggle6,
                                            R.id.toggle7, R.id.toggle8, R.id.toggle9
                                    };
                                    for (int k = 0; k < 9; k++) {
                                        toggles[k] = dialogView.findViewById(toggleIds[k]);
                                    }

                                    // 기능 버튼 찾기
                                    Button btnOk = dialogView.findViewById(R.id.btnOk);
                                    Button btnCancel = dialogView.findViewById(R.id.btnCancel);
                                    Button btnDelete = dialogView.findViewById(R.id.btnDelete);

                                    // [OK 버튼] : 선택된 숫자들을 메모판에 표시
                                    btnOk.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            for (int k = 0; k < 9; k++) {
                                                if (toggles[k].isChecked()) {
                                                    // 토글 켜짐 -> 해당 메모 보이기 (k+1 숫자)
                                                    targetBtn.memos[k].setText(String.valueOf(k + 1));
                                                    targetBtn.memos[k].setVisibility(View.VISIBLE);
                                                } else {
                                                    // 토글 꺼짐 -> 숨기기
                                                    targetBtn.memos[k].setText("");
                                                    targetBtn.memos[k].setVisibility(View.INVISIBLE);
                                                }
                                            }
                                            dialog.dismiss();
                                        }
                                    });

                                    // [CANCEL 버튼]
                                    btnCancel.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            dialog.dismiss();
                                        }
                                    });

                                    // [DELETE 버튼]
                                    btnDelete.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            for (int k = 0; k < 9; k++) {
                                                targetBtn.memos[k].setText("");
                                                targetBtn.memos[k].setVisibility(View.INVISIBLE);
                                            }
                                            dialog.dismiss();
                                        }
                                    });

                                    dialog.show();
                                    return true; // 롱클릭 이벤트 소비 (짧은 클릭 실행 방지)
                                }
                            });
                        }

                        // 서브 행에 버튼 추가
                        subRow.addView(buttons[row][col]);
                    }
                    // 서브 테이블에 행 추가
                    subTable.addView(subRow);
                }
                // 메인 행에 서브 테이블 추가
                mainRow.addView(subTable);
            }
            // 전체 테이블에 메인 행 추가
            tableLayout.addView(mainRow);
        }

    }
    private void setNumberPadListeners() {
        int[] numIds = {
                R.id.num1, R.id.num2, R.id.num3,
                R.id.num4, R.id.num5, R.id.num6,
                R.id.num7, R.id.num8, R.id.num9
        };

        // 1~9 버튼 리스너
        for (int i = 0; i < numIds.length; i++) {
            final int number = i + 1;
            findViewById(numIds[i]).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (isGameOver) return;
                    if (clickedButton != null) {
                        clickedButton.set(number); // 숫자 입력
                        checkConflict();           // 충돌 검사
                        numberPad.setVisibility(View.GONE); // 패드 숨기기
                        checkSuccess();
                    }
                }
            });
        }

        // DEL 버튼 (지우기)
        findViewById(R.id.del).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isGameOver) return; // 종료 시 무시
                if (clickedButton != null) {
                    clickedButton.set(0); // 0으로 설정하여 지움
                    checkConflict();      // 지웠으니 충돌 다시 검사
                    numberPad.setVisibility(View.GONE);
                }
            }
        });

        // CANCEL 버튼 (취소)
        findViewById(R.id.cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                numberPad.setVisibility(View.GONE); // 그냥 닫기
            }
        });
    }
    private void checkConflict() {
        //  초기화 (모든 버튼 배경 복구)
        hasConflict = false;// 충돌 여부 초기화
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                buttons[i][j].unsetConflict();
            }
        }

        // 검사
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int currentValue = buttons[i][j].getValue();
                if (currentValue == 0) continue;

                // (1) 가로 검사
                for (int k = 0; k < 9; k++) {
                    if (k == j) continue;
                    if (buttons[i][k].getValue() == currentValue) {
                        buttons[i][j].setConflict();
                        buttons[i][k].setConflict();
                        hasConflict = true;
                    }
                }
                // 세로 검사
                for (int k = 0; k < 9; k++) {
                    if (k == i) continue;
                    if (buttons[k][j].getValue() == currentValue) {
                        buttons[i][j].setConflict();
                        buttons[k][j].setConflict();
                        hasConflict = true;
                    }
                }
                // 3x3 블록 검사
                int startRow = (i / 3) * 3;
                int startCol = (j / 3) * 3;
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int row = startRow + r;
                        int col = startCol + c;
                        if (row == i && col == j) continue;
                        if (buttons[row][col].getValue() == currentValue) {
                            buttons[i][j].setConflict();
                            buttons[row][col].setConflict();
                            hasConflict = true;
                        }
                    }
                }
            }
        }
    }
    private void checkSuccess() {
        //  현재 충돌이 있으면 게임 종료 불가
        if (hasConflict) return;

        // 빈 칸이 있는지 확인
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (buttons[i][j].getValue() == 0) {
                    return; // 아직 빈 칸이 남음
                }
            }
        }

        // 빈칸 없음(0없음) AND 충돌 없음(hasConflict false)
        isGameOver = true;
        Toast.makeText(this, "게임 클리어! ", Toast.LENGTH_LONG).show();
    }
}


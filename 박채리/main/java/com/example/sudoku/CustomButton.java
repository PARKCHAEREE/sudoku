package com.example.sudoku;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

public class CustomButton extends FrameLayout {
    int row;
    int col;
    int value;
    // 숫자를 화면에 표시하기 위한 TextView 선언
    TextView textView;
    TextView[] memos = new TextView[9];
    // 생성자 파라미터 : Context, row, col
    public CustomButton(Context context, int row, int col) {
        super(context);
        // 전달받은 위치 정보 저장
        this.row = row;
        this.col = col;
        //TextView 생성 및 추가
        textView = new TextView(context);
        textView.setGravity(android.view.Gravity.CENTER);
        textView.setTextSize(22);
        textView.setTextColor(Color.GRAY);
        LayoutParams layoutParams = new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT);
        textView.setLayoutParams(layoutParams);

        addView(textView);
         // FrameLayout에 TextView를 자식으로 추가

        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        TableLayout memo = (TableLayout) layoutInflater.inflate(R.layout.layout_memo, null);
        memo.setLayoutParams(layoutParams);
        // 변환된 메모 레이아웃을 CustomButton에 추가
        addView(memo);

        //  반복문을 통해 xml 안의 작은 TextView들을 찾아 배열에 연결
        int k = 0;
        for(int i = 0; i < 3; i++) {
            TableRow tableRow = (TableRow) memo.getChildAt(i); // TableRow 찾기
            for(int j = 0; j < 3; j++, k++) {
                memos[k] = (TextView) tableRow.getChildAt(j); // TextView 찾기
            }
        }

        //Clickable 설정(버튼이 클릭 이벤트를 받을 수 있도록)
        setClickable(true);
        // 버튼을 누를 때와 뗄 때의 배경색이 달라지게
        setBackgroundResource(R.drawable.button_selector);
    }
    // 숫자를 설정하는 메소드
    public void set(int a) {
        this.value = a; // 내부 변수에 값 저장

        if (a == 0) {
            textView.setText(""); // 0이면 빈 칸으로 표시
        } else {
            textView.setText(String.valueOf(a)); // 1~9면 해당 숫자 표시
            // 숫자가 확정(1~9)되면, 적어놨던 메모들 지우기
            for(int k = 0; k < 9; k++) {
                memos[k].setText("");             // 글자 지우기
                memos[k].setVisibility(INVISIBLE); // 화면에서 숨기기
            }
        }
    }
    public int getValue() {
        return value;
    }
    public TextView getTextView() {
        return textView;
    }
    // 충돌 시 배경 빨간색
    public void setConflict() {
        setBackgroundColor(Color.RED);
    }

    // 충돌 해제 시 원래 배경으로 (LTGRAY)
    public void unsetConflict() {
        setBackgroundResource(R.drawable.button_selector);
    }

}

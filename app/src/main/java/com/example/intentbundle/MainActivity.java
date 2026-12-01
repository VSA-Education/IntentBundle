package com.example.intentbundle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends AppCompatActivity {

    Button next_btn;
    TextView tv;
    Thread t;
    EditText et;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //Устанавливает ресурс разметки активности
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Поиск элемента по id из разметки для получения ссылки на объект
        et = findViewById(R.id.et);
        next_btn = findViewById(R.id.next_btn);
        tv = findViewById(R.id.tv);

        //Установка слушателя нажатия на кнопку
        next_btn.setOnClickListener((v)->{
            //Создаём объект сообщения о намерении
            Intent intent = new Intent(this, MainActivity2.class);
            //т.к. Intent наследуется от Bundle (ключ-значение), то в него можно
            //сразу добавлять необходимые для передачи данные
            intent.putExtra("firstText", et.getText().toString());
            //Запуск новой активности с намерением
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Фоновый поток начнётся с открытием Activity
        // В методах класса Activity
        // нельзя делать цикл while(true), потому что
        // эти методы вызвает "в своём темпе и по своему хотению"
        // великий android, исходя из activity lifecycle
        t = new Thread(()->{
            //Для потокобезопасности используются типы Atomic
            // т.е. для того, чтобы потоки последовательно
            // изменяли значения и не входили в состояние гонки
            AtomicInteger i = new AtomicInteger(0);
            //Условно бесконечный цикл
            while(true){
                //В сторонних потоках нельзя обращаться к объектам,
                //созданным потоком отрисовки Android, потому что
                //он планирует вызовы заранее. Чтобы не было ситуаций
                //из разряда "Художник рисует, а кто-то со стороны
                //делает незапланированный мазок"
                tv.post(()->{
                    //Тело этой лямбды будет выполнятся в callback
                    //(обратном вызове) потоком отрисовки в потоке
                    //отрисовки, поэтому здесь вызов выглядит как обычно

                    //т.е. этот метод android обязуется вставить в свой
                    //план по отрисовке. Как, например: подошли к художнику
                    //и вместо собственно сделанной мазюки на холсте
                    //просим сделать её художника, который в свою
                    //очередь планирует её отрисовать тогда, когда сможет
                    tv.setText(String.valueOf(i.incrementAndGet()));
                });
                try {
                    //Если во время паузы происходит какое-то исключение, то
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    //throw new RuntimeException(e);
                    //Обрабатываем его самостоятельно:  отправляем
                    //запрос на завершение потока
                    Thread.currentThread().interrupt();
                    //И прерываем цикл while
                    break;
                }
            }
        });
        t.start();
    }

    //При сокрытии активности с экрана вызывается этот метод
    //При этом, андроид может завершить связанный с активностью
    //процесс, а за ним все связанные запущенные потоки. Поэтому
    //необходимо завершить поток вручную.
    @Override
    protected void onPause() {
        super.onPause();
        if (t != null) { //На всякий случай проверяем на null
            t.interrupt();
        }
    }
}
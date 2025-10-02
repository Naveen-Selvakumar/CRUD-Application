package com.example.myapplication;
 // Make sure this matches your package name

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapters.TodoAdapter;
import com.example.myapplication.models.TodoItem;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTask;
    private Button buttonAddUpdate;
    private RecyclerView recyclerViewTodos;
    private TodoAdapter todoAdapter;
    private List<TodoItem> todoList;

    private DatabaseReference databaseReference;

    private String currentEditItemId = null; // To keep track of the item being edited

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTask = findViewById(R.id.editTextTask);
        buttonAddUpdate = findViewById(R.id.buttonAddUpdate);
        recyclerViewTodos = findViewById(R.id.recyclerViewTodos);

        // Initialize Firebase
        databaseReference = FirebaseDatabase.getInstance().getReference("todos");

        todoList = new ArrayList<>();
        todoAdapter = new TodoAdapter(todoList);
        recyclerViewTodos.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTodos.setAdapter(todoAdapter);

        // Set up adapter item click listener for delete and update
        todoAdapter.setOnItemClickListener(new TodoAdapter.OnItemClickListener() {
            @Override
            public void onDeleteClick(int position) {
                deleteTodoItem(position);
            }

            @Override
            public void onCompleteClick(int position, boolean isChecked) {
                updateTodoCompletion(position, isChecked);
            }
        });

        buttonAddUpdate.setOnClickListener(v -> {
            String task = editTextTask.getText().toString().trim();
            if (TextUtils.isEmpty(task)) {
                editTextTask.setError("Task cannot be empty");
                return;
            }

            if (currentEditItemId == null) {
                // CREATE operation
                addTodoItem(task);
            } else {
                // UPDATE operation
                updateTodoItem(currentEditItemId, task);
            }
        });

        // READ operation: Listen for changes in Firebase
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                todoList.clear();
                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    TodoItem todoItem = postSnapshot.getValue(TodoItem.class);
                    if (todoItem != null) {
                        todoList.add(todoItem);
                    }
                }
                todoAdapter.updateList(todoList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(MainActivity.this, "Failed to load todos: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Set up long-press for editing
        recyclerViewTodos.addOnItemTouchListener(new RecyclerViewTouchListener(this, recyclerViewTodos, new RecyclerViewTouchListener.ClickListener() {
            @Override
            public void onClick(View view, int position) {
                // Regular click (could be used for something else, e.g., showing details)
            }

            @Override
            public void onLongClick(View view, int position) {
                // Long press for editing
                TodoItem itemToEdit = todoList.get(position);
                editTextTask.setText(itemToEdit.getTask());
                buttonAddUpdate.setText("Update Task");
                currentEditItemId = itemToEdit.getId();
            }
        }));
    }

    // CRUD: CREATE
    private void addTodoItem(String task) {
        String id = databaseReference.push().getKey(); // Generate a unique ID for the new item
        TodoItem newItem = new TodoItem(id, task, false);

        if (id != null) {
            databaseReference.child(id).setValue(newItem)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this, "Task added!", Toast.LENGTH_SHORT).show();
                        editTextTask.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Failed to add task: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    // CRUD: UPDATE (task description)
    private void updateTodoItem(String id, String newTask) {
        databaseReference.child(id).child("task").setValue(newTask)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Task updated!", Toast.LENGTH_SHORT).show();
                    editTextTask.setText("");
                    buttonAddUpdate.setText("Add Task"); // Reset button text
                    currentEditItemId = null; // Reset edit state
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to update task: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // CRUD: UPDATE (completion status)
    private void updateTodoCompletion(int position, boolean isChecked) {
        TodoItem item = todoList.get(position);
        databaseReference.child(item.getId()).child("completed").setValue(isChecked)
                .addOnSuccessListener(aVoid -> {
                    // UI will automatically update via ValueEventListener
                    Toast.makeText(MainActivity.this, "Task status updated!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    // CRUD: DELETE
    private void deleteTodoItem(int position) {
        TodoItem itemToDelete = todoList.get(position);
        String idToDelete = itemToDelete.getId();

        if (idToDelete != null) {
            databaseReference.child(idToDelete).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this, "Task deleted!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Failed to delete task: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}

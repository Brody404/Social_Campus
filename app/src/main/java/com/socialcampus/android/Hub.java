package com.socialcampus.android;

import android.app.ProgressDialog;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.design.widget.BottomNavigationView;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Layout;
import android.util.Log;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.firebase.client.Firebase;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Hub extends AppCompatActivity {
    Firebase reference1;
    public final static String EXTRA_MESSAGE = "com.ltm.ltmactionbar.MESSAGE";
    ImageView sendButton;
    EditText messageArea;
    ListView hubList;
    View layout;
    Button createButton;
    ArrayList<String> al = new ArrayList<>();
    int totalHubs = 0;
    ProgressDialog pd;
    SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d 'AT' HH:mm a");

    private BottomNavigationView.OnNavigationItemSelectedListener mOnNavigationItemSelectedListener
            = new BottomNavigationView.OnNavigationItemSelectedListener() {

        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            switch (item.getItemId()) {
                case R.id.navigation_hubs:
                    // goto Hubs
                    return true;
                case R.id.navigation_messages:
                    // goto messages
                    loadUsers();
                    return true;
                case R.id.navigation_profile:
                    // goto profile
                    return true;
            }
            return false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hub);

        BottomNavigationView navigation = (BottomNavigationView) findViewById(R.id.navigation);
        navigation.setOnNavigationItemSelectedListener(mOnNavigationItemSelectedListener);
        navigation.setSelectedItemId(R.id.navigation_hubs);

        createButton = (Button)findViewById(R.id.CreateHubButton);
        hubList = (ListView)findViewById(R.id.hubList);
        pd = new ProgressDialog(Hub.this);
        pd.setMessage("Loading...");
        pd.show();

        String url = "https://socialcampus-7c0ad.firebaseio.com/hubs.json";
        StringRequest request = new StringRequest(Request.Method.GET, url, new Response.Listener<String>(){
            @Override
            public void onResponse(String s) {
                doOnSuccess(s);
            }
        },new Response.ErrorListener(){
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                System.out.println("" + volleyError);
            }
        });
        RequestQueue rQueue = Volley.newRequestQueue(Hub.this);
        rQueue.add(request);

        hubList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Intent intent = new Intent(Hub.this, HubMessages.class);
                intent.putExtra(EXTRA_MESSAGE,al.get(position).toString());
                startActivity(intent);
            }
        });
    }
    public void doOnSuccess(String s){
        try {
            JSONObject obj = new JSONObject(s);

            Iterator i = obj.keys();
            String key = "";

            while(i.hasNext()){
                key = i.next().toString();
                al.add(key);
                totalHubs++;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        if(UserDetails.admin == 1)
            createButton.setVisibility(View.VISIBLE);

        if(totalHubs <1){
            hubList.setVisibility(View.GONE);
        }
        else{
            hubList.setVisibility(View.VISIBLE);
            hubList.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, al));
        }
        pd.dismiss();
    }

    public void loadUsers() {
        startActivity(new Intent(Hub.this, Users.class));
        finish();
    }


    public void createHub(View view) {
        Firebase.setAndroidContext(this);
        reference1 = new Firebase("https://socialcampus-7c0ad.firebaseio.com/hubs");
        sendButton = (ImageView)findViewById(R.id.sendButton);
        messageArea = (EditText)findViewById(R.id.messageArea);
        layout = findViewById(R.id.messageAreaHub);
        layout.setVisibility(View.VISIBLE);
        sendButton.setVisibility(View.VISIBLE);
        messageArea.setVisibility(View.VISIBLE);
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messageText = messageArea.getText().toString();
                if(!messageText.equals("")){
                    Map<String, String> map = new HashMap<String,String>();
                    String currentDateandTime = sdf.format(new Date());
                    map.put("message", "New Hub");
                    map.put("user", UserDetails.username);
                    map.put("time", currentDateandTime);
                    reference1.child(messageText).push().setValue(map);
                    messageArea.setText("");
                    layout.setVisibility(View.GONE);
                    sendButton.setVisibility(View.GONE);
                    messageArea.setVisibility(View.GONE);
                    // Hide keyboard
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    View view = getCurrentFocus();
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                    finish();
                    startActivity(getIntent());
        }}});
    }
}
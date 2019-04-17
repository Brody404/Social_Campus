package com.socialcampus.android;

import android.app.ProgressDialog;
import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Iterator;

public class Hub extends AppCompatActivity {
    public final static String EXTRA_MESSAGE = "com.ltm.ltmactionbar.MESSAGE";
    ListView hubList;
    Button usersButton;
    Button hubsButton;
    ArrayList<String> al = new ArrayList<>();
    int totalHubs = 0;
    ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hub);

        hubList = (ListView)findViewById(R.id.hubList);
        usersButton = (Button)findViewById(R.id.usersButton);
        hubsButton = (Button)findViewById(R.id.hubsButton);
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
        if(totalHubs <1){
            hubList.setVisibility(View.GONE);
        }
        else{
            hubList.setVisibility(View.VISIBLE);
            hubList.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, al));
        }
        usersButton.setVisibility(View.VISIBLE);
        hubsButton.setVisibility(View.VISIBLE);
        pd.dismiss();
    }

    public void loadUsers(View view) {
        startActivity(new Intent(Hub.this, Users.class));
        finish();
    }
}
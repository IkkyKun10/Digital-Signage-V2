package com.sentuh.feature_iot

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.net.wifi.WifiManager
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.sentuh.feature_iot.abstraction.BaseActivityBinding
import com.sentuh.feature_iot.databinding.ActivityMainIotBinding
import com.sentuh.feature_iot.pref.Session
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Timer
import kotlin.concurrent.schedule


class MainIOTActivity : BaseActivityBinding<ActivityMainIotBinding>() {
    private val timer = Timer()

    private lateinit var usbManager: UsbManager
    private lateinit var wifiManager: WifiManager
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val wifiList = ArrayList<String>()
    private val permissionRequestCode = 1
    private val ACTION_USB_PERMISSION = "com.sentuh.feature_iot.MainIOTActivity.USB_PERMISSION"

    private var DHCP = true

    private val wifiReceiver = object : BroadcastReceiver()
    {
        override fun onReceive(context: Context?, intent: Intent?)
        {
            val success = intent?.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false) ?: false
            if (success){
                scanSuccess()
            } else{
                scanFailure()
            }
        }
    }

    private lateinit var session: Session

    override val bindingInflater: (LayoutInflater) -> ActivityMainIotBinding
        get() = { ActivityMainIotBinding.inflate(layoutInflater) }

    override fun setupView() {

        // Find all available drivers from attached devices.
        val manager = getSystemService(USB_SERVICE) as UsbManager
        val availableDrivers: List<UsbSerialDriver> =
            UsbSerialProber.getDefaultProber().findAllDrivers(manager)
        if (availableDrivers.isEmpty()) {
            return
        }

        // Open a connection to the 1st USB Serial - make sure it is the IOT device
        val driver: UsbSerialDriver = availableDrivers[0] //First USB device
        if (manager.openDevice(driver.device) == null) askPermission(0)

        // Open a connection to the 2nd USB Serial - make sure this is the other device
        //val driver2: UsbSerialDriver = availableDrivers[1] //2nd USB device
        //if (manager.openDevice(driver2.device) == null) askPermission(1)

        val spinner: Spinner = findViewById(R.id.mySpinner) // Replace with your Spinner's ID

        // Create an ArrayAdapter using the string array and a default spinner layout
        ArrayAdapter.createFromResource(
            this,
            R.array.choose_connectivity, // Create this array in strings.xml (see below)
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            // Specify the layout to use when the list of choices appears
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            // Apply the adapter to the spinner
            spinner.adapter = adapter
        }

        val textIPAddr: TextView = findViewById(R.id.textView5) // Replace with your Spinner's ID
        val textSubnet: TextView = findViewById(R.id.textView6) // Replace with your Spinner's ID
        val textGateway: TextView = findViewById(R.id.textView7) // Replace with your Spinner's ID
        val textPrefDNS: TextView = findViewById(R.id.textView8) // Replace with your Spinner's ID
        val textName: TextView = findViewById(R.id.textView4) // Replace with your Spinner's ID
        val textPass: TextView = findViewById(R.id.textView2) // Replace with your Spinner's ID
        val editIP: EditText = findViewById(R.id.editTextIPAddr) // Replace with your Spinner's ID
        val editSubnet: EditText = findViewById(R.id.editSubnetMask) // Replace with your Spinner's ID
        val editGateway: EditText = findViewById(R.id.editGateway) // Replace with your Spinner's ID
        val editPrefDNS: EditText = findViewById(R.id.editPrefDNS) // Replace with your Spinner's ID
        val editSSID: EditText = findViewById(R.id.editTextName) // Replace with your Spinner's ID
        val editPassw: EditText = findViewById(R.id.editTextPassword) // Replace with your Spinner's ID

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                //Toast.makeText(this@InputWiFiIOTFormActivity, "Selected: $selectedItem", Toast.LENGTH_SHORT).show()

                // Do something with the selected item (DHCP or Auto)
                if (selectedItem == "DHCP") {
                    textIPAddr.visibility = View.GONE
                    textSubnet.visibility = View.GONE
                    textGateway.visibility = View.GONE
                    textPrefDNS.visibility = View.GONE
                    textName.visibility = View.VISIBLE
                    textPass.visibility = View.VISIBLE
                    editIP.visibility = View.GONE
                    editSubnet.visibility = View.GONE
                    editGateway.visibility = View.GONE
                    editPrefDNS.visibility = View.GONE
                    editSSID.visibility = View.VISIBLE
                    editPassw.visibility = View.VISIBLE
                    DHCP = true
                }
                else if (selectedItem == "Static") {
                    textIPAddr.visibility = View.VISIBLE
                    textSubnet.visibility = View.VISIBLE
                    textGateway.visibility = View.VISIBLE
                    textPrefDNS.visibility = View.VISIBLE
                    textName.visibility = View.GONE
                    textPass.visibility = View.GONE
                    editIP.visibility = View.VISIBLE
                    editSubnet.visibility = View.VISIBLE
                    editGateway.visibility = View.VISIBLE
                    editPrefDNS.visibility = View.VISIBLE
                    editSSID.visibility = View.GONE
                    editPassw.visibility = View.GONE
                    DHCP = false
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Another interface callback
            }
        }
        //Send date and time setting to IOT
        send_DatetimeIOT()

        with (binding) {
            btnSave.isEnabled = true//false
        }

        setAction()
        setView()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun send_DatetimeIOT()
    {
        //open the IOT port
        UsbSerialManager.openPort(this)
        val currentDateTime = LocalDateTime.now()
        val dateFormatter = DateTimeFormatter.ofPattern("dd,MM,yyyy,")
        val timeFormatter = DateTimeFormatter.ofPattern("HH,mm,ss")
        val formattedDate = currentDateTime.format(dateFormatter)
        val formattedTime = currentDateTime.format(timeFormatter)
        //send the time and date
        var data2 = "{\"set_waktu\":\"$formattedDate$formattedTime\"}\n"
        UsbSerialManager.writePort(data2.toByteArray())
        //UsbSerialManager.closePort2()
    }

    private fun askPermission(deviceNo:Int){
        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager

        // BroadcastReceiver for USB permission
        val usbReceiver = object : BroadcastReceiver()
        {
            override fun onReceive(context: Context, intent: Intent)
            {
                val action = intent.action
                if (ACTION_USB_PERMISSION == action)
                {
                    Log.d("USB", "BroadcastReceiver triggered")
                    synchronized(this){
                        val device: UsbDevice? =
                            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)){
                            device?.let {
                                // Permission granted, handle the USB device
                                Toast.makeText(context, "Permission granted", Toast.LENGTH_LONG).show()
                            }
                        }else{
                            // Permission denied
                            Toast.makeText(context, "Permission denied", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        // Register the receiver
        val filter = IntentFilter(ACTION_USB_PERMISSION)
        registerReceiver(usbReceiver, filter)

        // Find all available drivers from attached devices.
        val manager = getSystemService(USB_SERVICE) as UsbManager
        val availableDrivers: List<UsbSerialDriver> =
            UsbSerialProber.getDefaultProber().findAllDrivers(manager)
        if (availableDrivers.isEmpty()) {
            return
        }

        /*
                //only to check USB devices attached, comment it when no longer needed
                val deviceList = usbManager.deviceList
                if (deviceList.isNotEmpty()) {
                    val deviceLists = usbManager.deviceList.values.toList()
                    try {
                        Log.e("USB 0:", deviceLists[0].toString()) //position 0
                        Log.e("USB 1:", deviceLists[1].toString()) //position 1
                        Log.e("USB 2:", deviceLists[2].toString()) //position 2
                        Log.e("USB 3:", deviceLists[3].toString()) //position 3
                        Log.e("USB 4:", deviceLists[4].toString()) //position 4
                        Log.e("USB 5:", deviceLists[5].toString()) //position 5
                        Log.e("USB 6:", deviceLists[6].toString()) //position 6
                        Log.e("USB 7:", deviceLists[7].toString()) //position 7
                        Log.e("USB 8:", deviceLists[8].toString()) //position 8
                    }
                    catch (e: Exception{
                        Log.e("USB", "skip")
                    }
                }else{
                    Log.d("USB", "No USB device found")
                }
         */
        // Open a connection to the available driver.
        val driver: UsbSerialDriver = availableDrivers[deviceNo]
        var device = driver.device

        // Request permission for a specific USB device
        if (device != null)
        {
            Log.d("USB", "Device0 found: ${device.deviceName}")
            val permissionIntent = PendingIntent.getBroadcast(
                this,
                0,
                Intent(ACTION_USB_PERMISSION),
                PendingIntent.FLAG_UPDATE_CURRENT
            )
            usbManager.requestPermission(device, permissionIntent)
        } else {
            Log.d("USB", "No USB device found")
        }
    }

    private fun setAction () {
        session = Session(applicationContext)

        with(binding) {
            btnSave.setOnClickListener {
                saveSession()
                //backToHome()
            }

            btnSaveMQTT.setOnClickListener {
                saveMQTTParam()
                //backToHome()
            }

            btnHome.berandaBackButton.setOnClickListener {
                backToHome()
            }

            // Add TextWatcher to EditText
            editTextPassword.addTextChangedListener(object : TextWatcher
            {
                override fun afterTextChanged(s: Editable?) {
                    btnSave.isEnabled = !s.isNullOrEmpty()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    //btnSave.isEnabled = !s.isNullOrEmpty()
                }
            })
        }
    }

    private fun setView() {
        listView = findViewById(R.id.ssid_list_view)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, wifiList)
        listView.adapter = adapter

        wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), permissionRequestCode)
        }
        else
        {
            scanWifi()
        }

        with(binding) {
            listView.onItemClickListener = AdapterView.OnItemClickListener { parent, view, position, id ->
                val selectedSSID = wifiList[position]
                editTextName.setText(selectedSSID)
            }

            btnScan.setOnClickListener()
            {
                scanWifi()
            }
        }
    }

    // Handle permission result
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray)
    {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequestCode && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)
        {
            scanWifi()
        }else {
            // Permission denied, handle accordingly (e.g., show error message)
            Log.e("WiFi", "Location permission denied")
        }
    }

    private fun scanWifi() {
        registerReceiver(wifiReceiver, IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION))
        wifiManager.startScan()
    }

    private fun scanSuccess() {
        val results = wifiManager.scanResults
        wifiList.clear()
        for (scanResult in results) {
            if (scanResult.SSID.isNotEmpty()) {
                wifiList.add(scanResult.SSID)
            }
        }
        adapter.notifyDataSetChanged()
        unregisterReceiver(wifiReceiver)
    }


    private fun scanFailure() {
        // Handle failure (optional)
        unregisterReceiver(wifiReceiver)
    }

    private fun saveMQTTParam() {
        val server = binding.editNameServer.text.toString()
        val mQTTTopic = binding.editMQTTTopic.text.toString()
        val mQTTServer = binding.editMQTTServer.text.toString()
        val mQTTUser = binding.editMQTTUser.text.toString()
        val mQTTPass = binding.editMQTTPass.text.toString()
        val mQTTPort = binding.editMQTTPort.text.toString()
        val datanya =
            "{\"server\":\"$server\",\"mqtt_topic\":\"$mQTTTopic\",\"mqtt_server\":\"$mQTTServer\",\"mqtt_username\":\"$mQTTUser\",\"mqtt_password\":\"$mQTTPass\",\"mqtt_port\":\"$mQTTPort\"}\n"
        // make json:{"server":"http://devsign.sentuhdigital.id","mqtt_topic":"bni149","mqtt_server":"mq.sentuhdigital.id","mqtt_username":"admin1","mqtt_password":"admin2","mqtt_port":"1883"}

        UsbSerialManager.writePort(datanya.toByteArray()) //send json to IOT to setup the MQTT parameters
        timer.schedule(0, 200) {
            UsbSerialManager.readPort { data ->
                onNewData(data)
            }
        }
    }
    fun checkStringWithRegex(input: String, pattern: String): Boolean {
        val regex = Regex(pattern, RegexOption.IGNORE_CASE) // IGNORE_CASE makes it case-insensitive
        return regex.containsMatchIn(input)
    }

    private fun saveSession() {
        val ssidName = binding.editTextName.text.toString()
        val password = binding.editTextPassword.text.toString()
        val ipAddress = binding.editTextIPAddr.text.toString() + ","
        val prefDNS = binding.editPrefDNS.text.toString() + ","
        val gateWay = binding.editGateway.text.toString() + ","
        val subnetMask = binding.editSubnetMask.text.toString()

        var data2 =
            "{\"ssid\":\"$ssidName\", \"password\":\"$password\"}\n" // make json: {"ssid":"SENTUH-STARLINK","password":"Bismill4h"}
        if (!DHCP)
            data2 = "{\"set_ip_address\":\"$ipAddress$prefDNS$gateWay$subnetMask\"}\n" //make JSON: {"set_ip_address":"192,168,1,120,0,0,0,0,192,168,1,1,255,255,255,0"}
        UsbSerialManager.writePort(data2.toByteArray()) //send json to IOT to setup the WiFi
        timer.schedule(0, 200) {
            //runOnUiThread { Toast.makeText(applicationContext, "tesText", Toast.LENGTH_SHORT).show() }
            UsbSerialManager.readPort { data ->
                onNewData(data)
            }
        }

        runOnUiThread { Toast.makeText(applicationContext, "This settings are for IOT Device only, You must connect the Android Connectivity manually", Toast.LENGTH_SHORT).show() }

    }

    private fun onNewData(data: ByteArray?) {
        Log.e("Response", String(data!!))
        val texText = String(data)
        runOnUiThread { Toast.makeText(applicationContext, texText, Toast.LENGTH_SHORT).show() }
        val wordToFind1 = "Wifi ok"
        val wordToFind2 = "Wifi Terkoneksi"
        val isWordFound1 = checkStringWithRegex(texText, wordToFind1)
        val isWordFound2 = checkStringWithRegex(texText, wordToFind2)
        if (isWordFound1 || isWordFound2) {
            val ellipseDot: View = findViewById(R.id.ellipseDot)
            ellipseDot.setBackgroundResource(R.drawable.ellipse_dot_green)
            runOnUiThread{ Toast.makeText(applicationContext, "WiFi is OK", Toast.LENGTH_SHORT).show()}
        }

    }

    private fun backToHome() {
        timer.cancel()
        UsbSerialManager.closePort()
        finish()
    }
}
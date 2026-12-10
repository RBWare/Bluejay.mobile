package com.futo.platformplayer.views.overlays.slideup

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.isVisible
import com.futo.platformplayer.R
import com.futo.platformplayer.dp
import com.futo.platformplayer.views.others.Toggle

class SlideUpMenuItem : FrameLayout {

    private lateinit var _root: LinearLayout;
    private lateinit var _image: ImageView;
    private lateinit var _text: TextView;
    private lateinit var _subtext: TextView;
    private lateinit var _description: TextView;
    private var _switch: Toggle? = null;

    var selectedOption: Boolean = false;

    private var _parentClickListener: (()->Unit)? = null;

    var itemTag: Any? = null;

    constructor(context: Context, attrs: AttributeSet? = null): super(context, attrs) {
        init();
    }

    constructor(
        context: Context,
        imageRes: Int = 0,
        mainText: String,
        subText: String = "",
        description: String? = "",
        tag: Any?,
        call: (() -> Unit)? = null,
        invokeParent: Boolean = true,
        showSwitch: Boolean = false
    ): super(context){
        init();
        if (showSwitch)
            addSwitch();
        _image.setImageResource(imageRes);
        _text.text = mainText;
        _subtext.text = subText;

        if(description.isNullOrEmpty())
            _description.isVisible = false;
        else {
            _description.text = description;
            _description.isVisible = true;
        }
        this.itemTag = tag;

        if (call != null) {
            setOnClickListener {
                call.invoke();
                if(invokeParent)
                    _parentClickListener?.invoke();
            };
        }
    }

    private fun init(){
        LayoutInflater.from(context).inflate(R.layout.overlay_slide_up_menu_option, this, true);

        _root = findViewById(R.id.slide_up_menu_item_root);
        _image = findViewById(R.id.slide_up_menu_item_image);
        _text = findViewById(R.id.slide_up_menu_item_text);
        _subtext = findViewById(R.id.slide_up_menu_item_subtext);
        _description = findViewById(R.id.slide_up_menu_item_description);

        setOptionSelected(false);
    }

    //Bluejay: on/off options show a Material switch (as in the settings screen) instead of a slightly lighter background.
    //The whole row stays the click target, the switch only displays the state.
    private fun addSwitch() {
        val switch = Toggle(context).apply {
            isClickable = false;
            isFocusable = false;
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO;
        };
        _root.addView(switch, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            marginEnd = 15.dp(resources);
        });
        _switch = switch;

        ViewCompat.setAccessibilityDelegate(this, object : AccessibilityDelegateCompat() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.className = Switch::class.java.name;
                info.isCheckable = true;
                info.isChecked = selectedOption;
            }
        });
        setOptionSelected(selectedOption);
    }

    fun setOptionSelected(isSelected: Boolean): Boolean {
        selectedOption = isSelected;
        val switch = _switch;
        if (switch != null) {
            switch.setValue(isSelected);
            ViewCompat.setStateDescription(this, context.getString(if (isSelected) R.string.enabled else R.string.disabled));
        } else if (!isSelected) {
            _root.setBackgroundResource(R.drawable.background_slide_up_option);
        } else {
            _root.setBackgroundResource(R.drawable.background_slide_up_option_selected);
        }
        return isSelected;
    }

    fun setSubText(subText: String) {
        _subtext.text = subText
    }

    fun setParentClickListener(listener: (()->Unit)?) {
        _parentClickListener = listener;
    }
}
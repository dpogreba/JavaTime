package com.javatime.ui;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.*;
import androidx.core.content.ContextCompat;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.javatime.R;
import com.javatime.model.*;
public class CoffeeShopBottomSheet extends BottomSheetDialogFragment {
    private static final String AN="name",AR="rating",AW="wait",AA="address",AC="color";
    private View indicator; private TextView waitView;
    public static CoffeeShopBottomSheet newInstance(CoffeeShop shop) {
        CoffeeShopBottomSheet s = new CoffeeShopBottomSheet();
        Bundle a = new Bundle();
        a.putString(AN,shop.name); a.putFloat(AR,shop.rating);
        a.putString(AW,shop.busynessLevel.waitEstimate);
        a.putString(AA,shop.address); a.putInt(AC,shop.busynessLevel.colorRes);
        s.setArguments(a); return s;
    }
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.bottom_sheet_coffee_shop, c, false);
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle a = requireArguments();
        indicator = view.findViewById(R.id.busyness_indicator);
        waitView = view.findViewById(R.id.text_wait);
        ((TextView)view.findViewById(R.id.text_name)).setText(a.getString(AN));
        ((TextView)view.findViewById(R.id.text_address)).setText(a.getString(AA));
        float r = a.getFloat(AR);
        ((TextView)view.findViewById(R.id.text_rating)).setText(r>0 ? String.format("%.1f star",r) : "No rating");
        waitView.setText("Est. wait: "+a.getString(AW));
        indicator.setBackgroundColor(ContextCompat.getColor(requireContext(),a.getInt(AC)));
    }
    public void updateBusyness(BusynessLevel l) {
        if (!isAdded()||indicator==null) return;
        indicator.setBackgroundColor(ContextCompat.getColor(requireContext(),l.colorRes));
        waitView.setText("Est. wait: "+l.waitEstimate);
    }
}

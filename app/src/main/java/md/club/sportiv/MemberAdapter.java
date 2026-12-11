package md.club.sportiv;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

/**
 * Adaptor pentru afișarea membrilor în ListView (imagine + nume + detalii).
 */
public class MemberAdapter extends ArrayAdapter<Member> {

    private final LayoutInflater inflater;

    public MemberAdapter(Context context, List<Member> members) {
        super(context, R.layout.list_item_member, members);
        inflater = LayoutInflater.from(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.list_item_member, parent, false);
        }
        ImageView imageSport = view.findViewById(R.id.imageSport);
        TextView textName = view.findViewById(R.id.textName);
        TextView textInfo = view.findViewById(R.id.textInfo);

        Member m = getItem(position);
        if (m != null) {
            imageSport.setImageResource(SportUtils.iconFor(m.getSport()));
            textName.setText(m.getName() + (m.isActive() ? "" : "  (inactiv)"));
            textInfo.setText(String.format(Locale.US, "%s • %s • %.0f lei",
                    m.getSport(), m.getSubscription(), m.getTotalPrice()));
        }
        return view;
    }
}

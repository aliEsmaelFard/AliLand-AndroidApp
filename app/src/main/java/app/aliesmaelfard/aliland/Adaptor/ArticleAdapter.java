package app.aliesmaelfard.aliland.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;


import java.util.ArrayList;
import java.util.List;


import app.aliesmaelfard.aliland.Models.ArticleModel;
import app.aliesmaelfard.aliland.R;


public class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.ViewHolder>{


    private List<ArticleModel> list = new ArrayList<>();

    private OnItemClickListener listener;

    // Interface for click
    public interface OnItemClickListener {
        void onItemClick(ArticleModel item);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ArticleModel> items){
        list.clear();
        list.addAll(items);
        notifyDataSetChanged();
    }


    public void addItems(List<ArticleModel> items){

        int start = list.size();

        list.addAll(items);

        notifyItemRangeInserted(start,items.size());

    }

    public void clear() {

        list.clear();

        notifyDataSetChanged();

    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_article,parent,false);

        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {


        ArticleModel item = list.get(position);


        holder.title.setText(item.getTitle());
//        holder.excerpt.setText(item.getExcerpt());
        holder.date.setText(item.getDate());

        String imageUrl = item.getImage();

        Glide.with(holder.image.getContext())
                .load(imageUrl)
                .transform(
                        new CenterCrop(),
                        new RoundedCorners(30)
                )
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.image);

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });

    }


    @Override
    public int getItemCount() {
        return list.size();
    }




    static class ViewHolder extends RecyclerView.ViewHolder{


        ImageView image;
        TextView title,excerpt,date;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);


            image=itemView.findViewById(R.id.imgArticle);
            title=itemView.findViewById(R.id.tvTitle);
//            excerpt=itemView.findViewById(R.id.tvExcerpt);
            date=itemView.findViewById(R.id.tvDate);

        }
    }

}
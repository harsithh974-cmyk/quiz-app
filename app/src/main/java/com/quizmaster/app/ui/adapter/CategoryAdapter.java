package com.quizmaster.app.ui.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.quizmaster.app.R;
import com.quizmaster.app.model.Category;

import java.util.List;
import java.util.Map;

/**
 * Displays colorful gradient category cards with selection highlighting.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategorySelectedListener {
        void onCategorySelected(Category category);
    }

    private final List<Category> categories;
    private final Map<String, Integer> questionCounts;
    private final OnCategorySelectedListener listener;
    private String selectedCategoryId;

    public CategoryAdapter(List<Category> categories,
                           Map<String, Integer> questionCounts,
                           String selectedCategoryId,
                           OnCategorySelectedListener listener) {
        this.categories = categories;
        this.questionCounts = questionCounts;
        this.selectedCategoryId = selectedCategoryId;
        this.listener = listener;
    }

    public void setSelectedCategoryId(String categoryId) {
        this.selectedCategoryId = categoryId;
        notifyDataSetChanged();
    }

    public void updateCounts(Map<String, Integer> updatedCounts) {
        this.questionCounts.clear();
        this.questionCounts.putAll(updatedCounts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category cat = categories.get(position);
        boolean isSelected = cat.getId().equals(selectedCategoryId);

        holder.tvTitle.setText(cat.getDisplayName());
        holder.tvDesc.setText(cat.getDescription());
        Integer count = questionCounts.get(cat.getId());
        holder.tvCount.setText((count != null ? count : 0) + " Qs");
        holder.ivIcon.setImageResource(iconForCategory(cat));

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor(cat.getStartColorHex()), Color.parseColor(cat.getEndColorHex())}
        );
        gradient.setCornerRadius(44f);
        holder.gradientContainer.setBackground(gradient);

        holder.card.setStrokeColor(isSelected
                ? holder.itemView.getContext().getColor(R.color.electric_sky)
                : Color.TRANSPARENT);
        holder.card.setStrokeWidth(isSelected ? 7 : 0);
        holder.card.setScaleX(isSelected ? 1.02f : 1.0f);
        holder.card.setScaleY(isSelected ? 1.02f : 1.0f);

        holder.itemView.setOnClickListener(v -> {
            selectedCategoryId = cat.getId();
            notifyDataSetChanged();
            listener.onCategorySelected(cat);
        });
    }

    private int iconForCategory(Category category) {
        switch (category) {
            case SCIENCE:
                return R.drawable.ic_science;
            case HISTORY:
                return R.drawable.ic_history;
            case TECH:
                return R.drawable.ic_tech;
            case MATH:
                return R.drawable.ic_math;
            case ARTS:
                return R.drawable.ic_arts;
            case ALL_MIXED:
            default:
                return R.drawable.ic_mixed;
        }
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final LinearLayout gradientContainer;
        final ImageView ivIcon;
        final TextView tvCount;
        final TextView tvTitle;
        final TextView tvDesc;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardCategory);
            gradientContainer = itemView.findViewById(R.id.containerCategoryGradient);
            ivIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvCount = itemView.findViewById(R.id.tvCategoryCount);
            tvTitle = itemView.findViewById(R.id.tvCategoryTitle);
            tvDesc = itemView.findViewById(R.id.tvCategoryDesc);
        }
    }
}

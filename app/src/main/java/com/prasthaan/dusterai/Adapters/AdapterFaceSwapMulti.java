package com.prasthaan.dusterai.Adapters;

//public class AdapterFaceSwapMulti {
//}

import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.prasthaan.dusterai.Models.ModalFaceSwapMulti;
import com.prasthaan.dusterai.R;

import java.util.ArrayList;

public class AdapterFaceSwapMulti extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_FEATURE = 0;
    private static final int VIEW_TYPE_AD = 1;
    private static final String Native_AD_UNIT_ID_face_swap_multi_feat1 = "ca-app-pub-4827086355311757/7458435573";
    private final OnImagePickRequested listener;
    ActivityResultLauncher<PickVisualMediaRequest> imagePickerLauncherSourceFace;
    String development_test_ad = "ca-app-pub-3940256099942544/2247696110";
    ArrayList<ModalFaceSwapMulti> list;
    Context context;

    public AdapterFaceSwapMulti(ArrayList<ModalFaceSwapMulti> list, Context context, OnImagePickRequested listener) {
        this.listener = listener;
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_AD) {
            View adView = LayoutInflater.from(context).inflate(R.layout.native_ad_layout, parent, false);
            return new AdViewHolder(adView);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.single_item_multi_face_swap, parent, false);
            return new FeatureViewHolder(view);

        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == VIEW_TYPE_AD) {
            AdViewHolder adHolder = (AdViewHolder) holder;

//            AdLoader adLoader = new AdLoader.Builder(context, Native_AD_UNIT_ID_image_restoration_result_feat1) //prod ad
            AdLoader adLoader = new AdLoader.Builder(context, development_test_ad) //test ad
                    .forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
                        @Override
                        public void onNativeAdLoaded(NativeAd nativeAd) {
                            NativeAdView adView = (NativeAdView) LayoutInflater.from(context)
                                    .inflate(R.layout.native_ad_item, null);

                            DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
                            int screenWidth = displayMetrics.widthPixels;
                            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(screenWidth / 2, ViewGroup.LayoutParams.WRAP_CONTENT);
                            adView.setLayoutParams(layoutParams);


                            populateNativeADView(nativeAd, adView);

                            adHolder.adContainer.removeAllViews();
                            adHolder.adContainer.addView(adView);
                        }
                    })
                    .withAdListener(new com.google.android.gms.ads.AdListener() {
                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                            super.onAdFailedToLoad(adError);
                            Log.d("NativeAd", "Ad failed to load: " + adError.getMessage());

                            // Optionally hide or remove ad container
                            adHolder.adContainer.setVisibility(View.GONE);
                        }
                    })
                    .build();

            // Ads disabled: native ad loading commented out.
            // adLoader.loadAd(new AdRequest.Builder().build());
            adHolder.adContainer.setVisibility(View.GONE);

        } else {

            ModalFaceSwapMulti model = list.get(position);
            FeatureViewHolder featureHolder = (FeatureViewHolder) holder;
            Glide.with(context)
                    .load(model.getImage())  // This should be a String URL
//                    .placeholder(R.drawable.placeholder)  // optional: show while loading
//                    .error(R.drawable.error_image)        // optional: show on error
                    .into(featureHolder.imageView);
//            featureHolder.imageView.setImageResource(model.getImg());
//            featureHolder.textView.setText(model.getFeat_name());
            ((FeatureViewHolder) holder).imageViewSourceFaces.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onImagePick(holder.getAdapterPosition());
                    }


                }
            });


            Glide.with(context)
//                    .load(model.getSelectedImageUri())
                    .load(model.getSelectedImageUri() != null ? model.getSelectedImageUri() : model.getDefaultImageResId())
                    .into(featureHolder.imageViewSourceFaces);


        }
    }

    @Override
    public int getItemCount() {
        return list.size();

//        return list.size() > 0 ? list.size() + 1 : 0;
    }

    @Override
    public int getItemViewType(int position) {
        return VIEW_TYPE_FEATURE;


//        if (position == list.size()) {
//            return VIEW_TYPE_AD;
//        } else {
//            return VIEW_TYPE_FEATURE;
//        }

    }

    private void populateNativeADView(NativeAd nativeAd, NativeAdView adView) {
        // Set the media view.
        adView.setMediaView(adView.findViewById(R.id.ad_media));

        // Set other ad assets.
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
//        adView.setBodyView(adView.findViewById(R.id.ad_body));
//        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
//        adView.setPriceView(adView.findViewById(R.id.ad_price));
//        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
//        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));

        // The headline and mediaContent are guaranteed to be in every UnifiedNativeAd.
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        adView.getMediaView().setMediaContent(nativeAd.getMediaContent());

        // These assets aren't guaranteed to be in every UnifiedNativeAd, so it's important to
        // check before trying to display them.
//        if (nativeAd.getBody() == null) {
//            adView.getBodyView().setVisibility(View.INVISIBLE);
//        } else {
//            adView.getBodyView().setVisibility(View.VISIBLE);
//            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
//        }

//        if (nativeAd.getCallToAction() == null) {
//            adView.getCallToActionView().setVisibility(View.INVISIBLE);
//        } else {
//            adView.getCallToActionView().setVisibility(View.VISIBLE);
//            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
//        }

        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(
                    nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }

//        if (nativeAd.getPrice() == null) {
//            adView.getPriceView().setVisibility(View.INVISIBLE);
//        } else {
//            adView.getPriceView().setVisibility(View.VISIBLE);
//            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
//        }

        if (nativeAd.getStore() == null) {
            adView.getStoreView().setVisibility(View.INVISIBLE);
        } else {
            adView.getStoreView().setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }

//        if (nativeAd.getStarRating() == null) {
//            adView.getStarRatingView().setVisibility(View.INVISIBLE);
//        } else {
//            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
//            adView.getStarRatingView().setVisibility(View.VISIBLE);
//        }

//        if (nativeAd.getAdvertiser() == null) {
//            adView.getAdvertiserView().setVisibility(View.INVISIBLE);
//        } else {
//            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
//            adView.getAdvertiserView().setVisibility(View.VISIBLE);
//        }

        // This method tells the Google Mobile Ads SDK that you have finished populating your
        // native ad view with this native ad.
        adView.setNativeAd(nativeAd);
    }

    public interface OnImagePickRequested {
        void onImagePick(int adapterPosition);
    }

    public static class AdViewHolder extends RecyclerView.ViewHolder {
        //        ViewGroup adContainer;
        FrameLayout adContainer;

        public AdViewHolder(@NonNull View itemView) {
            super(itemView);
//            adContainer = itemView.findViewById(R.id.native_ad_container);
            adContainer = itemView.findViewById(R.id.adLayout);
        }
    }

    public static class FeatureViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        //        Button btn;
//        TextView textView;
        ImageView imageViewSourceFaces;

        public FeatureViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageViewFaceSwapMulti);
            imageViewSourceFaces = itemView.findViewById(R.id.buttonAddFaceSwapMulti);
//            btn = itemView.findViewById(R.id.button_download_face_resto_img);
//            textView = itemView.findViewById(R.id.feat_title);
        }
    }


}

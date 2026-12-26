// webpack dev server config for SPA routing
config.devServer = {
    ...config.devServer,
    historyApiFallback: true,
};

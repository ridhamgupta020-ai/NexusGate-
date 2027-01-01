import {test,expect} from "@playwright/test";
test("login screen explains identity provider setup or offers OIDC sign in",async({page})=>{
 await page.goto("/login");
 await expect(page.getByRole("heading",{name:"Welcome back"})).toBeVisible();
 if(process.env.VITE_OIDC_AUTHORITY&&process.env.VITE_OIDC_CLIENT_ID){await expect(page.getByRole("button",{name:/Continue with identity provider/})).toBeVisible();}
 else{await expect(page.getByRole("alert")).toContainText("Configure VITE_OIDC_AUTHORITY");}
});
